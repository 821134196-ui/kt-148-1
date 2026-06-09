package com.hospital.triage.enums;

import lombok.Getter;

@Getter
public enum QueueStatus {

    WAITING(0, "候诊中"),
    CALLING(1, "叫号中"),
    CONSULTING(2, "就诊中"),
    COMPLETED(3, "已完成"),
    MISSED(4, "过号"),
    CANCELLED(5, "已取消");

    private final Integer code;
    private final String desc;

    QueueStatus(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
