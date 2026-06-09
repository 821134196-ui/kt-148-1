package com.hospital.triage.entity.schedule;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hospital.triage.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dept")
public class Department extends BaseEntity {

    private String deptCode;

    private String deptName;

    private Long parentId;

    private String deptType;

    private Integer sortOrder;

    private Integer status;
}
