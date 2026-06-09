package com.hospital.triage.enums;

import lombok.Getter;

@Getter
public enum DoctorLevel {

    EXPERT(1, "专家号"),
    GENERAL(2, "普通号"),
    SPECIALIST(3, "专科号");

    private final Integer code;
    private final String desc;

    DoctorLevel(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
