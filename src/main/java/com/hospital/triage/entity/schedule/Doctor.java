package com.hospital.triage.entity.schedule;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hospital.triage.common.BaseEntity;
import com.hospital.triage.enums.DoctorLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("doctor")
public class Doctor extends BaseEntity {

    private String doctorCode;

    private String doctorName;

    private Long deptId;

    private DoctorLevel doctorLevel;

    private String title;

    private String specialty;

    private String avatar;

    private Integer status;
}
