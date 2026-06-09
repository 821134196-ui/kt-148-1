package com.hospital.triage.entity.queue;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hospital.triage.common.BaseEntity;
import com.hospital.triage.enums.PatientPriority;
import com.hospital.triage.enums.QueueStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("waiting_queue")
public class WaitingQueue extends BaseEntity {

    private Long registrationId;

    private String registrationNo;

    private Long patientId;

    private String patientName;

    private Long deptId;

    private Long doctorId;

    private Long roomId;

    private String numberCode;

    private PatientPriority priority;

    private Integer queueOrder;

    private Integer actualOrder;

    private QueueStatus status;

    private Integer missedCount;

    private Integer isRevisit;

    private LocalDateTime joinTime;

    private LocalDateTime firstCallTime;

    private LocalDateTime lastCallTime;

    private LocalDateTime startConsultTime;

    private LocalDateTime endConsultTime;

    private Integer consultDuration;
}
