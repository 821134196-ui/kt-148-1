package com.hospital.triage.entity.exam;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hospital.triage.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("exam_appointment")
public class ExamAppointment extends BaseEntity {

    private String examNo;

    private Long registrationId;

    private Long patientId;

    private String patientName;

    private String examType;

    private String examItemCode;

    private String examItemName;

    private Long examDeptId;

    private Long examRoomId;

    private LocalDate examDate;

    private String period;

    private LocalDateTime suggestTime;

    private Integer queueOrder;

    private Integer status;

    private LocalDateTime reportTime;

    private Integer reportNotified;
}
