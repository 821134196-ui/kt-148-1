package com.hospital.triage.dto;

import com.hospital.triage.enums.DoctorLevel;
import com.hospital.triage.enums.PatientPriority;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RegistrationDTO {

    private String patientName;

    private Integer patientAge;

    private String patientGender;

    private String patientPhone;

    private String idCardNo;

    private Long deptId;

    private Long doctorId;

    private DoctorLevel doctorLevel;

    private PatientPriority priority;

    private String symptomDesc;

    private Integer isEmergency;

    private Integer isRevisit;

    private LocalDate visitDate;

    private String period;

    private Integer sourceType;
}
