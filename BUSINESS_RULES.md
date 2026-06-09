# 医院分诊导诊与候诊队列优化系统 - 核心业务规则

## 一、项目模块划分

```
src/main/java/com/hospital/triage/
├── common/              # 公共基础类
│   ├── BaseEntity.java       # 基础实体
│   ├── Result.java           # 统一响应
│   ├── BusinessException.java# 业务异常
│   └── GlobalExceptionHandler.java
├── config/              # 配置类
│   ├── MybatisMetaObjectHandler.java
│   ├── RedisConfig.java
│   └── WebSocketConfig.java
├── controller/          # API控制层
│   ├── RegistrationController.java  # 挂号分诊
│   ├── QueueController.java         # 候诊队列
│   ├── ScheduleController.java      # 排班号源
│   └── ScreenController.java        # 大屏统计
├── dto/                 # 数据传输对象
├── vo/                  # 视图对象
├── enums/               # 枚举
│   ├── DoctorLevel.java
│   ├── PatientPriority.java
│   └── QueueStatus.java
├── entity/              # 实体
│   ├── schedule/        # 排班号源模块
│   ├── registration/    # 挂号模块
│   ├── triage/          # 分诊规则模块
│   ├── queue/           # 候诊队列模块
│   ├── estimate/        # 时间预估模块
│   ├── exam/            # 检查联动模块
│   └── notify/          # 通知推送模块
├── mapper/              # 数据访问层（按模块分）
├── service/             # 业务逻辑层
│   ├── schedule/NumberPoolService.java
│   ├── registration/RegistrationService.java
│   ├── triage/TriageRuleService.java
│   ├── queue/WaitingQueueService.java
│   ├── estimate/WaitingTimeEstimateService.java
│   ├── exam/ExamAppointmentService.java
│   ├── notify/NotifyService.java
│   ├── notify/WebSocketPushService.java
│   ├── notify/QueueWebSocketSession.java
│   ├── screen/BigScreenService.java
│   └── stats/StatisticsService.java
└── util/                # 工具类
    └── RedisDistributedLock.java
```

---

## 二、等候时间预估 - 可解释因子

### 2.1 预估模型

`WaitingTimeEstimateService.estimate()` 方法基于多因子加权计算，每个因子都可解释并返回给前端展示：

| 因子代码 | 因子名称 | 说明 | 计算方式 |
|---------|---------|------|---------|
| `AHEAD_COUNT` | 前方候诊人数 | 基础估算值 | 前方人数 × 默认人均时长（15分钟） |
| `HISTORY_AVG` | 医生历史接诊均值 | 基于历史数据修正 | (医生近30天平均时长 - 默认时长) × 前方人数 |
| `PRIORITY_EMERGENCY` | 急诊优先插队 | 急诊优先级处理 | 直接截断到10分钟以内 |
| `PRIORITY_ELDERLY` | 老人优先 | 65岁以上老人插队 | 总等待 × 70% |
| `REVISIT_FACTOR` | 复诊患者 | 复诊耗时较短 | -5分钟调整 |
| `DOCTOR_LEVEL` | 医生级别调整 | 专家号更细致 | +3~5分钟（按专家/普通区分） |
| `REAL_TIME_DEVIATION` | 实时偏差校正 | 今日接诊节奏偏差 | EMA指数移动平均，校正系数0.3 |

### 2.2 偏差校正机制

- 每次就诊完成后，调用 `recordDeviation()` 记录实际时长与预估值的偏差
- 使用指数移动平均（EMA）算法平滑偏差，避免单次异常影响过大
- 校正系数 0.3 表示：新偏差占30%权重，历史累积偏差占70%
- 偏差缓存于Redis，key: `estimate:deviation:doctor:{doctorId}`，TTL 24小时

### 2.3 返回结果示例

```json
{
  "estimatedWaitMinutes": 45,
  "estimatedConsultTime": "2024-01-15T10:45:00",
  "factors": [
    {"factorCode": "AHEAD_COUNT", "factorName": "前方候诊人数", "impactMinutes": 45, "description": "前方有3位患者，按人均15分钟估算"},
    {"factorCode": "HISTORY_AVG", "factorName": "医生历史接诊均值", "impactMinutes": 6, "description": "该医生近30天平均接诊时长17分钟"},
    {"factorCode": "REAL_TIME_DEVIATION", "factorName": "实时偏差校正", "impactMinutes": -6, "description": "基于今日接诊节奏校正，偏差-6分钟"}
  ]
}
```

---

## 三、过号重排与优先队列规则

### 3.1 优先级体系（`PatientPriority`）

| 优先级 | code | 入队位置 | 说明 |
|-------|------|---------|------|
| EMERGENCY | 2 | **第1位** | 急诊患者，强制插队到最前 |
| ELDERLY | 1 | 老人优先区末尾 | 65岁以上老人，排在所有老人之后、普通患者之前 |
| REVISIT | 3 | 当前就诊+2位后 | 复诊患者，插入到正在就诊后第2位 |
| NORMAL | 0 | 队列末尾 | 普通患者，正常排队 |

### 3.2 入队位置计算逻辑（`calculateInsertPosition()`）

```
急诊患者 → 固定位置 1
老人患者 → 当前所有优先级≥1的患者人数 + 1
复诊患者 → 正在就诊/叫号中的人数 + 2（配置项 revisit-insert-position）
普通患者 → 当前最大序号 + 1
```

**注意**：插入后，该位置之后的所有普通患者 `actual_order` 自动 +1 顺延。

### 3.3 过号重排规则（`handleMissed()`）

| 配置项 | 默认值 | 说明 |
|-------|-------|------|
| `missed-requeue-penalty` | 3 | 过号后向后移动的位数惩罚 |
| `max-missed-count` | 3 | 最大允许过号次数，超限自动取消 |

处理流程：
1. 过号计数 +1
2. 若 `missed_count >= 3` → 状态改为 CANCELLED，取消本次挂号资格
3. 否则 → 新位置 = `当前最大序号 + 3`，状态改回 WAITING

### 3.4 复诊插队规则

- `is_revisit = 1` 的挂号自动获得 REVISIT 优先级
- 插入位置 = 当前正在就诊（CALLING/CONSULTING）人数 + `revisit-insert-position`
- 默认插入到正在就诊的患者之后第2位，确保复诊能较快看上

---

## 四、号源并发扣减机制

### 4.1 双层锁策略

**第一层：Redis分布式锁**（`RedisDistributedLock`）
- 锁粒度：每个排班一个锁 `number_pool:lock:{scheduleId}`
- 锁超时：10秒（避免死锁）
- Lua脚本保证原子解锁（只能由加锁者释放）
- 作用：防止同一排班瞬间大量请求击穿到DB

**第二层：数据库乐观锁**（`NumberPool.version`）
- `@Version` 注解 + `deductNumberWithLock()` 自定义SQL
- SQL: `UPDATE number_pool SET status=2, version=version+1 WHERE id=? AND status=1 AND version=?`
- 影响行数 = 0 表示已被其他线程占用，抛异常提示重试

### 4.2 扣减流程（`NumberPoolService.allocateNumber()`）

```
1. 查找医生当日排班
2. 获取Redis分布式锁（失败则抛"号源繁忙"）
3. SELECT ... FOR UPDATE 查询第一个可约号源
4. 乐观锁UPDATE扣减号源（version校验）
5. 更新排班表已预约数 reserved_quota + 1
6. finally释放Redis锁
7. 返回号源信息
```

### 4.3 号源状态流转

```
1（可约） → 2（已约） → 3（已退）
```

- 状态 1：可预约，正常扣减目标
- 状态 2：已被挂号占用
- 状态 3：退号后释放，可重新进入号源池

---

## 五、WebSocket实时推送

### 5.1 连接端点

```
医生端： ws://host:8080/api/ws/queue/doctor/{doctorId}
候诊大屏：ws://host:8080/api/ws/queue/screen/all
```

### 5.2 推送触发时机

- `callNext()` 叫号时 → `broadcastQueueUpdate(doctorId)`
- `completeConsult()` 就诊完成 → 自动推送更新
- `handleMissed()` 过号重排 → 自动推送更新
- 新患者 `joinQueue()` 入队 → 自动推送更新

### 5.3 消息格式

推送消息为当前医生的活跃队列 JSON 数组，包含每位患者的排队状态、优先级、号码等信息。

---

## 六、检查联动与通知占位

### 6.1 检查预约

- 就诊中医生开立检查后，调用 `ExamAppointmentService.createAppointment()`
- 自动分配建议检查时间（默认30分钟后）
- 检查号独立排队，与门诊队列解耦

### 6.2 报告通知占位

- 报告出具后调用 `markReportReady()`
- 发送短信/微信通知（当前为占位实现，实际对接需接入短信网关/微信模板消息API）
- 通知记录落库 `notify_record` 表，便于追溯

### 6.3 到号提醒

- `ahead-positions: 3`：当前方还有3位患者时触发即将到号提醒
- 叫号时发送到号提醒
- 通知渠道占位：`SMS_WECHAT`，实际项目对接阿里云短信/微信服务号模板消息

---

## 七、统计指标

| 指标 | 说明 | 计算方式 |
|-----|------|---------|
| 接诊量 | 当日总接诊人数 | `COUNT(status=COMPLETED)` |
| 平均就诊时长 | 接诊耗时均值 | `AVG(consult_duration)` |
| 过号率 | 过号患者比例 | `COUNT(MISSED) / COUNT(*)` |
| 科室负荷 | 完成率/饱和度 | `COMPLETED / TOTAL` |
| 当前候诊人数 | 正在等待的患者数 | `COUNT(WAITING)` |

统计维度支持：按医生日统计、按科室日统计。

---

## 八、配置项说明（application.yml）

```yaml
triage:
  queue:
    priority-age-threshold: 65      # 老人优先年龄阈值
    missed-requeue-penalty: 3        # 过号重排惩罚位数
    revisit-insert-position: 2       # 复诊插队位置
    max-missed-count: 3              # 最大过号次数
  estimate:
    default-consult-minutes: 15      # 默认就诊时长
    history-window-days: 30          # 历史数据窗口
    deviation-correction-rate: 0.3   # 偏差校正系数
    min-wait-minutes: 5              # 最小等待时间
  notify:
    ahead-positions: 3               # 提前N位提醒
```
