package com.hospital.triage.service.stats;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hospital.triage.entity.queue.WaitingQueue;
import com.hospital.triage.enums.QueueStatus;
import com.hospital.triage.mapper.queue.WaitingQueueMapper;
import com.hospital.triage.vo.StatsVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class StatisticsService {

    @Resource
    private WaitingQueueMapper queueMapper;

    public StatsVO getDoctorDailyStats(Long doctorId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        List<WaitingQueue> queues = queueMapper.selectList(
                new LambdaQueryWrapper<WaitingQueue>()
                        .eq(WaitingQueue::getDoctorId, doctorId)
                        .ge(WaitingQueue::getCreateTime, startOfDay)
                        .lt(WaitingQueue::getCreateTime, endOfDay));

        int totalCount = queues.size();
        int completedCount = (int) queues.stream()
                .filter(q -> q.getStatus() == QueueStatus.COMPLETED).count();
        int missedCount = (int) queues.stream()
                .filter(q -> q.getStatus() == QueueStatus.MISSED).count();

        double avgDuration = queues.stream()
                .filter(q -> q.getConsultDuration() != null && q.getConsultDuration() > 0)
                .mapToInt(WaitingQueue::getConsultDuration)
                .average().orElse(0);

        int waitingCount = (int) queues.stream()
                .filter(q -> q.getStatus() == QueueStatus.WAITING).count();
        double loadRatio = totalCount > 0 ? (double) completedCount / totalCount : 0;

        StatsVO vo = new StatsVO();
        vo.setDoctorId(doctorId);
        vo.setStatsDate(date);
        vo.setTotalCount(totalCount);
        vo.setCompletedCount(completedCount);
        vo.setMissedCount(missedCount);
        vo.setMissedRate(totalCount > 0 ? (double) missedCount / totalCount : 0);
        vo.setAvgConsultDuration((int) avgDuration);
        vo.setCurrentWaitingCount(waitingCount);
        vo.setLoadRatio(loadRatio);

        return vo;
    }

    public StatsVO getDeptDailyStats(Long deptId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.plusDays(1).atStartOfDay();

        List<WaitingQueue> queues = queueMapper.selectList(
                new LambdaQueryWrapper<WaitingQueue>()
                        .eq(WaitingQueue::getDeptId, deptId)
                        .ge(WaitingQueue::getCreateTime, startOfDay)
                        .lt(WaitingQueue::getCreateTime, endOfDay));

        int totalCount = queues.size();
        int completedCount = (int) queues.stream()
                .filter(q -> q.getStatus() == QueueStatus.COMPLETED).count();

        double avgDuration = queues.stream()
                .filter(q -> q.getConsultDuration() != null && q.getConsultDuration() > 0)
                .mapToInt(WaitingQueue::getConsultDuration)
                .average().orElse(0);

        StatsVO vo = new StatsVO();
        vo.setDeptId(deptId);
        vo.setStatsDate(date);
        vo.setTotalCount(totalCount);
        vo.setCompletedCount(completedCount);
        vo.setAvgConsultDuration((int) avgDuration);
        vo.setLoadRatio(totalCount > 0 ? (double) completedCount / totalCount : 0);

        return vo;
    }
}
