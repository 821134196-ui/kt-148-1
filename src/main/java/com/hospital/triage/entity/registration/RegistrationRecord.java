package com.hospital.triage.entity.registration;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hospital.triage.common.BaseEntity;
import com.hospital.triage.enums.DoctorLevel;
import com.hospital.triage.enums.PatientPriority;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("registration_record")
public class RegistrationRecord extends BaseEntity {

    private String registrationNo;

    private Long patientId;

    private String patientName;

    private Integer patientAge;

    private String patientGender;

    private String patientPhone;

    private String idCardNo;

    private Long deptId;

    private Long doctorId;

    private Long roomId;

    private Long scheduleId;

    private Long numberPoolId;

    private String numberCode;

    private DoctorLevel doctorLevel;

    private PatientPriority priority;

    private String symptomDesc;

    private Integer isEmergency;

    private Integer isRevisit;

    private LocalDate visitDate;

    private String period;

    private LocalDateTime registerTime;

    private Integer sourceType;

    private Integer status;
}
