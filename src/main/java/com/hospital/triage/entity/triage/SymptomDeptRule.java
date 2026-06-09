package com.hospital.triage.entity.triage;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hospital.triage.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("symptom_dept_rule")
public class SymptomDeptRule extends BaseEntity {

    private String symptomCode;

    private String symptomName;

    private String keyword;

    private Long deptId;

    private String deptName;

    private Integer matchWeight;

    private Integer isEmergency;

    private String remark;

    private Integer status;
}
