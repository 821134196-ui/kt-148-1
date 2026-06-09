CREATE DATABASE IF NOT EXISTS hospital_triage DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hospital_triage;

CREATE TABLE dept (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dept_code VARCHAR(32) NOT NULL COMMENT '科室编码',
    dept_name VARCHAR(64) NOT NULL COMMENT '科室名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父科室ID',
    dept_type VARCHAR(16) COMMENT '科室类型:CLINIC-门诊,EMERGENCY-急诊,EXAM-检查',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    status INT DEFAULT 1 COMMENT '状态:1-启用,0-停用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    UNIQUE KEY uk_dept_code (dept_code)
) ENGINE=InnoDB COMMENT='科室表';

CREATE TABLE doctor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    doctor_code VARCHAR(32) NOT NULL COMMENT '医生工号',
    doctor_name VARCHAR(32) NOT NULL COMMENT '医生姓名',
    dept_id BIGINT NOT NULL COMMENT '所属科室ID',
    doctor_level INT COMMENT '医生级别:1-专家,2-普通,3-专科',
    title VARCHAR(32) COMMENT '职称',
    specialty VARCHAR(255) COMMENT '擅长领域',
    avatar VARCHAR(255) COMMENT '头像',
    status INT DEFAULT 1 COMMENT '状态:1-在职,0-离职',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    UNIQUE KEY uk_doctor_code (doctor_code)
) ENGINE=InnoDB COMMENT='医生表';

CREATE TABLE consult_room (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_code VARCHAR(32) NOT NULL COMMENT '诊室编码',
    room_name VARCHAR(64) NOT NULL COMMENT '诊室名称',
    dept_id BIGINT NOT NULL COMMENT '所属科室ID',
    floor VARCHAR(16) COMMENT '楼层',
    location VARCHAR(128) COMMENT '位置描述',
    status INT DEFAULT 1 COMMENT '状态:1-启用,0-停用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    UNIQUE KEY uk_room_code (room_code)
) ENGINE=InnoDB COMMENT='诊室表';

CREATE TABLE doctor_schedule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    doctor_id BIGINT NOT NULL COMMENT '医生ID',
    dept_id BIGINT NOT NULL COMMENT '科室ID',
    room_id BIGINT NOT NULL COMMENT '诊室ID',
    doctor_level INT COMMENT '挂号级别:1-专家号,2-普通号',
    schedule_date DATE NOT NULL COMMENT '出诊日期',
    period VARCHAR(8) NOT NULL COMMENT '时段:AM-上午,PM-下午',
    start_time TIME COMMENT '开始时间',
    end_time TIME COMMENT '结束时间',
    total_quota INT DEFAULT 0 COMMENT '总号源数',
    reserved_quota INT DEFAULT 0 COMMENT '已预约数',
    status INT DEFAULT 1 COMMENT '状态:1-正常,0-停诊',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    KEY idx_doctor_date (doctor_id, schedule_date),
    KEY idx_dept_date (dept_id, schedule_date)
) ENGINE=InnoDB COMMENT='医生排班表';

CREATE TABLE number_pool (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    schedule_id BIGINT NOT NULL COMMENT '排班ID',
    doctor_id BIGINT NOT NULL COMMENT '医生ID',
    dept_id BIGINT NOT NULL COMMENT '科室ID',
    room_id BIGINT NOT NULL COMMENT '诊室ID',
    doctor_level INT COMMENT '医生级别',
    schedule_date DATE NOT NULL COMMENT '出诊日期',
    period VARCHAR(8) NOT NULL COMMENT '时段',
    number_index INT NOT NULL COMMENT '序号',
    number_code VARCHAR(32) NOT NULL COMMENT '号码编号',
    suggest_time TIME COMMENT '建议就诊时间',
    status INT DEFAULT 1 COMMENT '状态:1-可约,2-已约,3-已退',
    version INT DEFAULT 0 COMMENT '乐观锁版本号',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    UNIQUE KEY uk_schedule_number (schedule_id, number_index),
    KEY idx_status (status)
) ENGINE=InnoDB COMMENT='号源池表';

CREATE TABLE registration_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    registration_no VARCHAR(64) NOT NULL COMMENT '挂号单号',
    patient_id BIGINT COMMENT '患者ID',
    patient_name VARCHAR(32) NOT NULL COMMENT '患者姓名',
    patient_age INT COMMENT '年龄',
    patient_gender VARCHAR(8) COMMENT '性别',
    patient_phone VARCHAR(16) COMMENT '手机号',
    id_card_no VARCHAR(32) COMMENT '身份证号',
    dept_id BIGINT NOT NULL COMMENT '挂号科室',
    doctor_id BIGINT NOT NULL COMMENT '挂号医生',
    room_id BIGINT COMMENT '诊室',
    schedule_id BIGINT COMMENT '排班ID',
    number_pool_id BIGINT COMMENT '号源ID',
    number_code VARCHAR(32) COMMENT '号码',
    doctor_level INT COMMENT '医生级别',
    priority INT DEFAULT 0 COMMENT '优先级:0-普通,1-老人,2-急诊,3-复诊',
    symptom_desc VARCHAR(512) COMMENT '症状描述',
    is_emergency INT DEFAULT 0 COMMENT '是否急诊:0-否,1-是',
    is_revisit INT DEFAULT 0 COMMENT '是否复诊:0-否,1-是',
    visit_date DATE NOT NULL COMMENT '就诊日期',
    period VARCHAR(8) COMMENT '时段',
    register_time DATETIME COMMENT '挂号时间',
    source_type INT COMMENT '来源:1-窗口,2-自助机,3-APP,4-微信',
    status INT DEFAULT 1 COMMENT '状态:1-有效,2-已取消,3-已完成',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    UNIQUE KEY uk_registration_no (registration_no)
) ENGINE=InnoDB COMMENT='挂号记录表';

CREATE TABLE symptom_dept_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    symptom_code VARCHAR(32) COMMENT '症状编码',
    symptom_name VARCHAR(64) COMMENT '症状名称',
    keyword VARCHAR(512) COMMENT '匹配关键词，逗号分隔',
    dept_id BIGINT NOT NULL COMMENT '推荐科室ID',
    dept_name VARCHAR(64) COMMENT '推荐科室名称',
    match_weight INT DEFAULT 10 COMMENT '匹配权重',
    is_emergency INT DEFAULT 0 COMMENT '是否急诊症状',
    remark VARCHAR(255) COMMENT '备注',
    status INT DEFAULT 1 COMMENT '状态:1-启用,0-停用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
) ENGINE=InnoDB COMMENT='症状-科室分诊规则表';

CREATE TABLE waiting_queue (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    registration_id BIGINT NOT NULL COMMENT '挂号单ID',
    registration_no VARCHAR(64) COMMENT '挂号单号',
    patient_id BIGINT COMMENT '患者ID',
    patient_name VARCHAR(32) COMMENT '患者姓名',
    dept_id BIGINT NOT NULL COMMENT '科室ID',
    doctor_id BIGINT NOT NULL COMMENT '医生ID',
    room_id BIGINT COMMENT '诊室ID',
    number_code VARCHAR(32) COMMENT '号码',
    priority INT DEFAULT 0 COMMENT '优先级',
    queue_order INT COMMENT '原始排队序号',
    actual_order INT COMMENT '实际排队序号',
    status INT DEFAULT 0 COMMENT '状态:0-候诊,1-叫号中,2-就诊中,3-已完成,4-过号,5-已取消',
    missed_count INT DEFAULT 0 COMMENT '过号次数',
    is_revisit INT DEFAULT 0 COMMENT '是否复诊',
    join_time DATETIME COMMENT '入队时间',
    first_call_time DATETIME COMMENT '首次叫号时间',
    last_call_time DATETIME COMMENT '最近叫号时间',
    start_consult_time DATETIME COMMENT '开始就诊时间',
    end_consult_time DATETIME COMMENT '结束就诊时间',
    consult_duration INT COMMENT '就诊时长(分钟)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    KEY idx_doctor_status (doctor_id, status),
    KEY idx_registration (registration_id)
) ENGINE=InnoDB COMMENT='候诊队列表';

CREATE TABLE exam_appointment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    exam_no VARCHAR(64) NOT NULL COMMENT '检查单号',
    registration_id BIGINT COMMENT '关联挂号ID',
    patient_id BIGINT COMMENT '患者ID',
    patient_name VARCHAR(32) COMMENT '患者姓名',
    exam_type VARCHAR(16) COMMENT '检查类型:LAB-检验,IMAGE-影像,OTHER-其他',
    exam_item_code VARCHAR(32) COMMENT '检查项目编码',
    exam_item_name VARCHAR(128) COMMENT '检查项目名称',
    exam_dept_id BIGINT COMMENT '检查科室ID',
    exam_room_id BIGINT COMMENT '检查室ID',
    exam_date DATE COMMENT '检查日期',
    period VARCHAR(8) COMMENT '时段',
    suggest_time DATETIME COMMENT '建议检查时间',
    queue_order INT COMMENT '排队序号',
    status INT DEFAULT 0 COMMENT '状态:0-待检查,1-检查中,2-已完成,3-已取消',
    report_time DATETIME COMMENT '报告出具时间',
    report_notified INT DEFAULT 0 COMMENT '报告是否已通知:0-否,1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    UNIQUE KEY uk_exam_no (exam_no)
) ENGINE=InnoDB COMMENT='检查预约表';

CREATE TABLE consult_duration_stats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    doctor_id BIGINT NOT NULL COMMENT '医生ID',
    dept_id BIGINT COMMENT '科室ID',
    stats_date DATE NOT NULL COMMENT '统计日期',
    total_count INT DEFAULT 0 COMMENT '接诊人数',
    avg_duration INT DEFAULT 0 COMMENT '平均就诊时长(分钟)',
    median_duration INT DEFAULT 0 COMMENT '中位数时长',
    p90_duration INT DEFAULT 0 COMMENT 'P90分位时长',
    expert_duration INT DEFAULT 0 COMMENT '专家号平均时长',
    general_duration INT DEFAULT 0 COMMENT '普通号平均时长',
    revisit_duration INT DEFAULT 0 COMMENT '复诊平均时长',
    first_visit_duration INT DEFAULT 0 COMMENT '初诊平均时长',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    UNIQUE KEY uk_doctor_date (doctor_id, stats_date)
) ENGINE=InnoDB COMMENT='就诊时长统计表';

CREATE TABLE notify_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    notify_no VARCHAR(64) NOT NULL COMMENT '通知编号',
    patient_id BIGINT COMMENT '患者ID',
    patient_name VARCHAR(32) COMMENT '患者姓名',
    patient_phone VARCHAR(16) COMMENT '患者手机号',
    notify_type VARCHAR(32) COMMENT '通知类型',
    notify_channel VARCHAR(32) COMMENT '通知渠道:SMS-短信,WECHAT-微信,APP-站内',
    title VARCHAR(128) COMMENT '通知标题',
    content VARCHAR(1024) COMMENT '通知内容',
    related_id BIGINT COMMENT '关联业务ID',
    related_type VARCHAR(32) COMMENT '关联业务类型',
    status INT DEFAULT 0 COMMENT '状态:0-待发送,1-已发送,2-失败',
    send_time DATETIME COMMENT '发送时间',
    fail_reason VARCHAR(255) COMMENT '失败原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    UNIQUE KEY uk_notify_no (notify_no)
) ENGINE=InnoDB COMMENT='通知记录表';

INSERT INTO dept (dept_code, dept_name, dept_type, sort_order) VALUES
('NEIKE', '内科', 'CLINIC', 1),
('WAIKE', '外科', 'CLINIC', 2),
('ERKE', '儿科', 'CLINIC', 3),
('FUKE', '妇产科', 'CLINIC', 4),
('YANKE', '眼科', 'CLINIC', 5),
('KOUQIANG', '口腔科', 'CLINIC', 6),
('PIFU', '皮肤科', 'CLINIC', 7),
('JIZHEN', '急诊科', 'EMERGENCY', 10),
('JIANCHA', '检验科', 'EXAM', 20),
('YINGXIANG', '影像科', 'EXAM', 21);

INSERT INTO consult_room (room_code, room_name, dept_id, floor, location) VALUES
('NK001', '内科1诊室', 1, '3F', '3楼东侧'),
('NK002', '内科2诊室', 1, '3F', '3楼东侧'),
('WK001', '外科1诊室', 2, '3F', '3楼西侧'),
('EK001', '儿科1诊室', 3, '2F', '2楼东侧'),
('FK001', '妇产科1诊室', 4, '4F', '4楼西侧');

INSERT INTO symptom_dept_rule (symptom_code, symptom_name, keyword, dept_id, dept_name, match_weight, is_emergency) VALUES
('FEVER', '发热', '发烧,发热,高烧,低烧,体温高', 3, '儿科', 20, 0),
('COUGH', '咳嗽', '咳嗽,咳痰,喉咙痛,嗓子疼,气管炎', 1, '内科', 15, 0),
('STOMACH', '胃痛', '胃痛,肚子疼,腹痛,腹泻,恶心,呕吐', 1, '内科', 15, 0),
('HEADACHE', '头痛', '头痛,头晕,偏头痛,眩晕', 1, '内科', 15, 0),
('CHEST_PAIN', '胸痛', '胸痛,胸闷,心慌,心悸,呼吸困难', 1, '内科', 30, 1),
('TRAUMA', '外伤', '外伤,骨折,扭伤,擦伤,出血', 2, '外科', 25, 1),
('SKIN_RASH', '皮疹', '皮疹,瘙痒,过敏,红疹,荨麻疹', 7, '皮肤科', 15, 0),
('EYE_PROBLEM', '眼部不适', '眼睛疼,视力模糊,眼红,流泪', 5, '眼科', 15, 0),
('TOOTHACHE', '牙痛', '牙痛,牙疼,牙龈肿,蛀牙', 6, '口腔科', 15, 0);
