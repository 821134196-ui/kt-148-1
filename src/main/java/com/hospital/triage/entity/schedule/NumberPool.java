package com.hospital.triage.entity.schedule;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.hospital.triage.common.BaseEntity;
import com.hospital.triage.enums.DoctorLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("number_pool")
public class NumberPool extends BaseEntity {

    private Long scheduleId;

    private Long doctorId;

    private Long deptId;

    private Long roomId;

    private DoctorLevel doctorLevel;

    private LocalDate scheduleDate;

    private String period;

    private Integer numberIndex;

    private String numberCode;

    private LocalTime suggestTime;

    private Integer status;

    @Version
    private Integer version;
}
