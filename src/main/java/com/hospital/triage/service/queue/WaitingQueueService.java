package com.hospital.triage.service.queue;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hospital.triage.common.BusinessException;
import com.hospital.triage.entity.queue.WaitingQueue;
import com.hospital.triage.entity.registration.RegistrationRecord;
import com.hospital.triage.enums.PatientPriority;
import com.hospital.triage.enums.QueueStatus;
import com.hospital.triage.mapper.queue.WaitingQueueMapper;
import com.hospital.triage.service.notify.NotifyService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class WaitingQueueService {

    @Resource
    private WaitingQueueMapper queueMapper;

    @Resource
    private NotifyService notifyService;

    @Value("${triage.queue.missed-requeue-penalty:3}")
    private int missedRequeuePenalty;

    @Value("${triage.queue.revisit-insert-position:2}")
    private int revisitInsertPosition;

    @Value("${triage.queue.max-missed-count:3}")
    private int maxMissedCount;

    @Transactional(rollbackFor = Exception.class)
    public WaitingQueue joinQueue(RegistrationRecord registration) {
        Integer maxOrder = queueMapper.selectMaxOrderByDoctor(registration.getDoctorId());
        int nextOrder = (maxOrder == null ? 0 : maxOrder) + 1;

        int actualOrder = calculateInsertPosition(registration, nextOrder);

        WaitingQueue queue = new WaitingQueue();
        queue.setRegistrationId(registration.getId());
        queue.setRegistrationNo(registration.getRegistrationNo());
        queue.setPatientId(registration.getPatientId());
        queue.setPatientName(registration.getPatientName());
        queue.setDeptId(registration.getDeptId());
        queue.setDoctorId(registration.getDoctorId());
        queue.setRoomId(registration.getRoomId());
        queue.setNumberCode(registration.getNumberCode());
        queue.setPriority(registration.getPriority());
        queue.setQueueOrder(nextOrder);
        queue.setActualOrder(actualOrder);
        queue.setStatus(QueueStatus.WAITING);
        queue.setMissedCount(0);
        queue.setIsRevisit(registration.getIsRevisit());
        queue.setJoinTime(LocalDateTime.now());
        queueMapper.insert(queue);

        adjustOrdersAfterInsert(registration.getDoctorId(), actualOrder);
        log.info("患者入队: queueId={}, numberCode={}, order={}", queue.getId(), queue.getNumberCode(), actualOrder);
        return queue;
    }

    private int calculateInsertPosition(RegistrationRecord registration, int defaultOrder) {
        PatientPriority priority = registration.getPriority();
        if (priority == PatientPriority.EMERGENCY) {
            return 1;
        }
        if (priority == PatientPriority.ELDERLY) {
            return Math.max(1, getNextPriorityPosition(registration.getDoctorId(), PatientPriority.ELDERLY));
        }
        if (priority == PatientPriority.REVISIT) {
            List<WaitingQueue> active = queueMapper.selectActiveQueueByDoctor(registration.getDoctorId());
            long consultingCount = active.stream()
                    .filter(q -> q.getStatus() == QueueStatus.CONSULTING || q.getStatus() == QueueStatus.CALLING)
                    .count();
            return (int) consultingCount + revisitInsertPosition;
        }
        return defaultOrder;
    }

    private int getNextPriorityPosition(Long doctorId, PatientPriority priority) {
        List<WaitingQueue> active = queueMapper.selectActiveQueueByDoctor(doctorId);
        return (int) active.stream()
                .filter(q -> q.getPriority() == priority || q.getPriority() == PatientPriority.EMERGENCY)
                .count() + 1;
    }

    private void adjustOrdersAfterInsert(Long doctorId, int insertedOrder) {
        List<WaitingQueue> active = queueMapper.selectActiveQueueByDoctor(doctorId);
        active.stream()
                .filter(q -> q.getActualOrder() >= insertedOrder && q.getStatus() == QueueStatus.WAITING)
                .forEach(q -> {
                    q.setActualOrder(q.getActualOrder() + 1);
                    queueMapper.updateOrder(q.getId(), q.getActualOrder());
                });
    }

    @Transactional(rollbackFor = Exception.class)
    public WaitingQueue callNext(Long doctorId) {
        List<WaitingQueue> active = queueMapper.selectActiveQueueByDoctor(doctorId);
        WaitingQueue next = active.stream()
                .filter(q -> q.getStatus() == QueueStatus.WAITING)
                .min((a, b) -> {
                    int priorityCompare = b.getPriority().getCode() - a.getPriority().getCode();
                    if (priorityCompare != 0) return priorityCompare;
                    return a.getActualOrder() - b.getActualOrder();
                })
                .orElseThrow(() -> new BusinessException("暂无候诊患者"));

        next.setStatus(QueueStatus.CALLING);
        if (next.getFirstCallTime() == null) {
            next.setFirstCallTime(LocalDateTime.now());
        }
        next.setLastCallTime(LocalDateTime.now());
        queueMapper.updateById(next);

        notifyService.sendCallNotify(next);
        log.info("叫号: queueId={}, numberCode={}", next.getId(), next.getNumberCode());
        return next;
    }

    @Transactional(rollbackFor = Exception.class)
    public void markConsulting(Long queueId) {
        WaitingQueue queue = queueMapper.selectById(queueId);
        if (queue == null) {
            throw new BusinessException("队列记录不存在");
        }
        queue.setStatus(QueueStatus.CONSULTING);
        queue.setStartConsultTime(LocalDateTime.now());
        queueMapper.updateById(queue);
    }

    @Transactional(rollbackFor = Exception.class)
    public void completeConsult(Long queueId) {
        WaitingQueue queue = queueMapper.selectById(queueId);
        if (queue == null) {
            throw new BusinessException("队列记录不存在");
        }
        queue.setStatus(QueueStatus.COMPLETED);
        queue.setEndConsultTime(LocalDateTime.now());
        if (queue.getStartConsultTime() != null) {
            int duration = (int) java.time.Duration.between(queue.getStartConsultTime(), queue.getEndConsultTime()).toMinutes();
            queue.setConsultDuration(Math.max(duration, 1));
        }
        queueMapper.updateById(queue);
    }

    @Transactional(rollbackFor = Exception.class)
    public WaitingQueue handleMissed(Long queueId) {
        WaitingQueue queue = queueMapper.selectById(queueId);
        if (queue == null) {
            throw new BusinessException("队列记录不存在");
        }

        queue.setMissedCount(queue.getMissedCount() + 1);
        if (queue.getMissedCount() >= maxMissedCount) {
            queue.setStatus(QueueStatus.CANCELLED);
            queueMapper.updateById(queue);
            log.info("患者过号次数超限，已取消: queueId={}", queueId);
            return queue;
        }

        Integer maxOrder = queueMapper.selectMaxOrderByDoctor(queue.getDoctorId());
        int newOrder = (maxOrder == null ? 0 : maxOrder) + missedRequeuePenalty;
        queue.setActualOrder(newOrder);
        queue.setStatus(QueueStatus.WAITING);
        queue.setLastCallTime(LocalDateTime.now());
        queueMapper.updateById(queue);

        log.info("过号重排: queueId={}, 新位置={}", queueId, newOrder);
        return queue;
    }

    public List<WaitingQueue> getActiveQueueByDoctor(Long doctorId) {
        return queueMapper.selectActiveQueueByDoctor(doctorId);
    }

    public int countAheadPatients(Long doctorId, Integer currentOrder) {
        return queueMapper.countAheadPatients(doctorId, currentOrder);
    }

    public Integer getAvgConsultDuration(Long doctorId, int days) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        Integer avg = queueMapper.selectAvgDurationByDoctor(doctorId, startTime);
        return avg == null || avg == 0 ? 15 : avg;
    }
}
