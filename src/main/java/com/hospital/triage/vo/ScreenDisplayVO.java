package com.hospital.triage.vo;

import com.hospital.triage.enums.PatientPriority;
import com.hospital.triage.enums.QueueStatus;
import lombok.Data;

@Data
public class ScreenDisplayVO {

    private String numberCode;

    private String patientName;

    private QueueStatus status;

    private String doctorName;

    private String deptName;

    private Long roomId;

    private PatientPriority priority;
}
