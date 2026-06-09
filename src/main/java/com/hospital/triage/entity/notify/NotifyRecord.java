package com.hospital.triage.entity.notify;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hospital.triage.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("notify_record")
public class NotifyRecord extends BaseEntity {

    private String notifyNo;

    private Long patientId;

    private String patientName;

    private String patientPhone;

    private String notifyType;

    private String notifyChannel;

    private String title;

    private String content;

    private Long relatedId;

    private String relatedType;

    private Integer status;

    private LocalDateTime sendTime;

    private String failReason;
}
