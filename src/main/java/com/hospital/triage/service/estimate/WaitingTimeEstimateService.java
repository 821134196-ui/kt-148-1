package com.hospital.triage.service.estimate;

import com.hospital.triage.entity.queue.WaitingQueue;
import com.hospital.triage.enums.DoctorLevel;
import com.hospital.triage.enums.PatientPriority;
import com.hospital.triage.mapper.queue.WaitingQueueMapper;
import com.hospital.triage.service.queue.WaitingQueueService;
import com.hospital.triage.vo.EstimateFactorVO;
import com.hospital.triage.vo.WaitingTimeEstimateVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class WaitingTimeEstimateService {

    @Resource
    private WaitingQueueService queueService;

    @Resource
    private WaitingQueueMapper queueMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${triage.estimate.default-consult-minutes:15}")
    private int defaultConsultMinutes;

    @Value("${triage.estimate.history-window-days:30}")
    private int historyWindowDays;

    @Value("${triage.estimate.deviation-correction-rate:0.3}")
    private double deviationCorrectionRate;

    @Value("${triage.estimate.min-wait-minutes:5}")
    private int minWaitMinutes;

    private static final String DEVIATION_CACHE_KEY = "estimate:deviation:doctor:";

    public WaitingTimeEstimateVO estimate(WaitingQueue queue) {
        List<EstimateFactorVO> factors = new ArrayList<>();
        int totalMinutes = 0;

        int aheadCount = queueService.countAheadPatients(queue.getDoctorId(), queue.getActualOrder());
        factors.add(new EstimateFactorVO(
                "AHEAD_COUNT", "前方候诊人数", aheadCount * defaultConsultMinutes,
                String.format("前方有%d位患者，按人均%d分钟估算", aheadCount, defaultConsultMinutes)
        ));
        totalMinutes += aheadCount * defaultConsultMinutes;

        int historyAvg = queueService.getAvgConsultDuration(queue.getDoctorId(), historyWindowDays);
        int historyFactor = (historyAvg - defaultConsultMinutes) * aheadCount;
        if (historyFactor != 0) {
            factors.add(new EstimateFactorVO(
                    "HISTORY_AVG", "医生历史接诊均值", historyFactor,
                    String.format("该医生近%d天平均接诊时长%d分钟", historyWindowDays, historyAvg)
            ));
            totalMinutes += historyFactor;
        }

        if (queue.getPriority() == PatientPriority.EMERGENCY) {
            factors.add(new EstimateFactorVO(
                    "PRIORITY_EMERGENCY", "急诊优先插队", -Math.max(0, totalMinutes - 10),
                    "急诊患者优先就诊，预估等待大幅缩短"
            ));
            totalMinutes = Math.min(totalMinutes, 10);
        } else if (queue.getPriority() == PatientPriority.ELDERLY) {
            int elderlyDiscount = (int) (totalMinutes * 0.3);
            factors.add(new EstimateFactorVO(
                    "PRIORITY_ELDERLY", "老人优先", -elderlyDiscount,
                    "65岁以上老人享受优先就诊"
            ));
            totalMinutes -= elderlyDiscount;
        }

        if (queue.getIsRevisit() != null && queue.getIsRevisit() == 1) {
            factors.add(new EstimateFactorVO(
                    "REVISIT_FACTOR", "复诊患者", -5,
                    "复诊通常开药/查看报告，耗时较短，可提前安排"
            ));
            totalMinutes -= 5;
        }

        int expertAdjustment = calculateDoctorLevelAdjustment(queue);
        if (expertAdjustment != 0) {
            factors.add(new EstimateFactorVO(
                    "DOCTOR_LEVEL", "医生级别调整", expertAdjustment,
                    "专家号接诊通常更细致，耗时略长"
            ));
            totalMinutes += expertAdjustment;
        }

        int currentDeviation = getCachedDeviation(queue.getDoctorId());
        if (currentDeviation != 0) {
            factors.add(new EstimateFactorVO(
                    "REAL_TIME_DEVIATION", "实时偏差校正", currentDeviation,
                    String.format("基于今日接诊节奏校正，偏差%d分钟", currentDeviation)
            ));
            totalMinutes += currentDeviation;
        }

        totalMinutes = Math.max(totalMinutes, minWaitMinutes);

        WaitingTimeEstimateVO vo = new WaitingTimeEstimateVO();
        vo.setQueueId(queue.getId());
        vo.setNumberCode(queue.getNumberCode());
        vo.setPatientName(queue.getPatientName());
        vo.setCurrentPosition(queue.getActualOrder());
        vo.setAheadCount(aheadCount);
        vo.setEstimatedWaitMinutes(totalMinutes);
        vo.setEstimatedConsultTime(LocalDateTime.now().plusMinutes(totalMinutes));
        vo.setFactors(factors);

        return vo;
    }

    private int calculateDoctorLevelAdjustment(WaitingQueue queue) {
        return 0;
    }

    public void recordDeviation(Long doctorId, int actualMinutes, int estimatedMinutes) {
        int deviation = actualMinutes - estimatedMinutes;
        String key = DEVIATION_CACHE_KEY + doctorId;

        Integer cached = (Integer) redisTemplate.opsForValue().get(key);
        int currentDeviation = cached == null ? 0 : cached;

        int newDeviation = (int) (currentDeviation * (1 - deviationCorrectionRate)
                + deviation * deviationCorrectionRate);

        redisTemplate.opsForValue().set(key, newDeviation, 24, TimeUnit.HOURS);
        log.info("记录时间偏差: doctorId={}, actual={}, estimated={}, correctedDeviation={}",
                doctorId, actualMinutes, estimatedMinutes, newDeviation);
    }

    private int getCachedDeviation(Long doctorId) {
        String key = DEVIATION_CACHE_KEY + doctorId;
        Integer deviation = (Integer) redisTemplate.opsForValue().get(key);
        return deviation == null ? 0 : deviation;
    }
}
