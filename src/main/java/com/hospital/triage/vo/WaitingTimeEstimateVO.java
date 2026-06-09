package com.hospital.triage.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class WaitingTimeEstimateVO {

    private Long queueId;

    private String numberCode;

    private String patientName;

    private Integer currentPosition;

    private Integer aheadCount;

    private Integer estimatedWaitMinutes;

    private LocalDateTime estimatedConsultTime;

    private List<EstimateFactorVO> factors;
}
