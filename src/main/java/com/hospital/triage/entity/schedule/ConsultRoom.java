package com.hospital.triage.entity.schedule;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hospital.triage.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("consult_room")
public class ConsultRoom extends BaseEntity {

    private String roomCode;

    private String roomName;

    private Long deptId;

    private String floor;

    private String location;

    private Integer status;
}
