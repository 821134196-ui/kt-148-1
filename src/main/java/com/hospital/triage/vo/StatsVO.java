package com.hospital.triage.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class StatsVO {

    private Long doctorId;

    private Long deptId;

    private LocalDate statsDate;

    private Integer totalCount;

    private Integer completedCount;

    private Integer missedCount;

    private Double missedRate;

    private Integer avgConsultDuration;

    private Integer currentWaitingCount;

    private Double loadRatio;
}
