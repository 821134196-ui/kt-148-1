package com.hospital.triage.entity.schedule;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hospital.triage.common.BaseEntity;
import com.hospital.triage.enums.DoctorLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("doctor_schedule")
public class DoctorSchedule extends BaseEntity {

    private Long doctorId;

    private Long deptId;

    private Long roomId;

    private DoctorLevel doctorLevel;

    private LocalDate scheduleDate;

    private String period;

    private LocalTime startTime;

    private LocalTime endTime;

    private Integer totalQuota;

    private Integer reservedQuota;

    private Integer status;
}
