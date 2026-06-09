package com.hospital.triage.service.notify;

import cn.hutool.core.util.IdUtil;
import com.hospital.triage.entity.exam.ExamAppointment;
import com.hospital.triage.entity.notify.NotifyRecord;
import com.hospital.triage.entity.queue.WaitingQueue;
import com.hospital.triage.mapper.notify.NotifyRecordMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class NotifyService {

    @Resource
    private NotifyRecordMapper notifyRecordMapper;

    @Resource
    private WebSocketPushService webSocketPushService;

    @Value("${triage.notify.ahead-positions:3}")
    private int aheadPositions;

    public void sendCallNotify(WaitingQueue queue) {
        String content = String.format("【叫号提醒】请%s到%s诊室就诊，您的号码%s",
                queue.getPatientName(), queue.getRoomId(), queue.getNumberCode());
        createNotify(queue, "CALL_NOTIFY", "SMS_WECHAT", "到号提醒", content);

        webSocketPushService.broadcastQueueUpdate(queue.getDoctorId());
    }

    public void sendAheadNotify(WaitingQueue queue, int aheadCount) {
        if (aheadCount <= aheadPositions) {
            String content = String.format("【候诊提醒】您前面还有%d位患者，号码%s，请做好就诊准备",
                    aheadCount, queue.getNumberCode());
            createNotify(queue, "AHEAD_NOTIFY", "SMS_WECHAT", "即将到号", content);
        }
    }

    public void sendExamReportNotify(ExamAppointment exam) {
        String content = String.format("【报告提醒】您的%s检查报告已出具，请及时查看",
                exam.getExamItemName());

        NotifyRecord record = new NotifyRecord();
        record.setNotifyNo("NFY" + IdUtil.getSnowflakeNextIdStr());
        record.setPatientId(exam.getPatientId());
        record.setPatientName(exam.getPatientName());
        record.setNotifyType("EXAM_REPORT");
        record.setNotifyChannel("SMS_WECHAT");
        record.setTitle("检查报告出具通知");
        record.setContent(content);
        record.setRelatedId(exam.getId());
        record.setRelatedType("EXAM");
        record.setStatus(1);
        record.setSendTime(LocalDateTime.now());
        notifyRecordMapper.insert(record);

        log.info("检查报告通知已发送占位: patient={}, exam={}", exam.getPatientName(), exam.getExamNo());
    }

    private void createNotify(WaitingQueue queue, String type, String channel,
                               String title, String content) {
        NotifyRecord record = new NotifyRecord();
        record.setNotifyNo("NFY" + IdUtil.getSnowflakeNextIdStr());
        record.setPatientId(queue.getPatientId());
        record.setPatientName(queue.getPatientName());
        record.setNotifyType(type);
        record.setNotifyChannel(channel);
        record.setTitle(title);
        record.setContent(content);
        record.setRelatedId(queue.getId());
        record.setRelatedType("QUEUE");
        record.setStatus(1);
        record.setSendTime(LocalDateTime.now());
        notifyRecordMapper.insert(record);

        log.info("通知已发送占位: type={}, patient={}, content={}", type, queue.getPatientName(), content);
    }
}
