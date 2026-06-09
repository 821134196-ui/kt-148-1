package com.hospital.triage.service.exam;

import cn.hutool.core.util.IdUtil;
import com.hospital.triage.entity.exam.ExamAppointment;
import com.hospital.triage.entity.queue.WaitingQueue;
import com.hospital.triage.mapper.exam.ExamAppointmentMapper;
import com.hospital.triage.service.notify.NotifyService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
public class ExamAppointmentService {

    @Resource
    private ExamAppointmentMapper examMapper;

    @Resource
    private NotifyService notifyService;

    @Transactional(rollbackFor = Exception.class)
    public ExamAppointment createAppointment(WaitingQueue queue, String examType,
                                              String examItemCode, String examItemName,
                                              Long examDeptId, Long examRoomId) {
        ExamAppointment exam = new ExamAppointment();
        exam.setExamNo("EXAM" + IdUtil.getSnowflakeNextIdStr());
        exam.setRegistrationId(queue.getRegistrationId());
        exam.setPatientId(queue.getPatientId());
        exam.setPatientName(queue.getPatientName());
        exam.setExamType(examType);
        exam.setExamItemCode(examItemCode);
        exam.setExamItemName(examItemName);
        exam.setExamDeptId(examDeptId);
        exam.setExamRoomId(examRoomId);
        exam.setExamDate(java.time.LocalDate.now());
        exam.setPeriod(determinePeriod());
        exam.setSuggestTime(calculateSuggestTime(examDeptId));
        exam.setStatus(0);
        exam.setReportNotified(0);
        examMapper.insert(exam);

        log.info("检查预约创建: examNo={}, item={}", exam.getExamNo(), examItemName);
        return exam;
    }

    private String determinePeriod() {
        int hour = LocalDateTime.now().getHour();
        return hour < 12 ? "AM" : "PM";
    }

    private LocalDateTime calculateSuggestTime(Long examDeptId) {
        return LocalDateTime.now().plusMinutes(30);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markReportReady(String examNo) {
        ExamAppointment exam = examMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ExamAppointment>()
                        .eq(ExamAppointment::getExamNo, examNo));
        if (exam != null) {
            exam.setReportTime(LocalDateTime.now());
            exam.setReportNotified(1);
            exam.setStatus(2);
            examMapper.updateById(exam);

            notifyService.sendExamReportNotify(exam);
            log.info("检查报告出具通知: examNo={}", examNo);
        }
    }
}
