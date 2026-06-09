package com.hospital.triage.enums;

import lombok.Getter;

@Getter
public enum PatientPriority {

    NORMAL(0, "普通"),
    ELDERLY(1, "老人优先"),
    EMERGENCY(2, "急诊优先"),
    REVISIT(3, "复诊优先");

    private final Integer code;
    private final String desc;

    PatientPriority(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
