package com.hospital.triage.vo;

import com.hospital.triage.enums.PatientPriority;
import com.hospital.triage.enums.QueueStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WaitingQueueVO {

    private Long id;

    private String registrationNo;

    private Long patientId;

    private String patientName;

    private Long deptId;

    private String deptName;

    private Long doctorId;

    private String doctorName;

    private Long roomId;

    private String roomName;

    private String numberCode;

    private PatientPriority priority;

    private Integer queueOrder;

    private Integer actualOrder;

    private QueueStatus status;

    private Integer estimatedWaitMinutes;

    private LocalDateTime joinTime;
}
