package com.hospital.triage.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstimateFactorVO {

    private String factorCode;

    private String factorName;

    private Integer impactMinutes;

    private String description;
}
