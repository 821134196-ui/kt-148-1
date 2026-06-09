package com.hospital.triage.entity.estimate;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hospital.triage.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("consult_duration_stats")
public class ConsultDurationStats extends BaseEntity {

    private Long doctorId;

    private Long deptId;

    private LocalDate statsDate;

    private Integer totalCount;

    private Integer avgDuration;

    private Integer medianDuration;

    private Integer p90Duration;

    private Integer expertDuration;

    private Integer generalDuration;

    private Integer revisitDuration;

    private Integer firstVisitDuration;
}
