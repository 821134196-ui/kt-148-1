package com.hospital.triage.service.schedule;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hospital.triage.common.BusinessException;
import com.hospital.triage.entity.schedule.DoctorSchedule;
import com.hospital.triage.entity.schedule.NumberPool;
import com.hospital.triage.mapper.schedule.DoctorScheduleMapper;
import com.hospital.triage.mapper.schedule.NumberPoolMapper;
import com.hospital.triage.util.RedisDistributedLock;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class NumberPoolService {

    @Resource
    private NumberPoolMapper numberPoolMapper;

    @Resource
    private DoctorScheduleMapper doctorScheduleMapper;

    @Resource
    private RedisDistributedLock redisLock;

    private static final String LOCK_PREFIX = "number_pool:lock:";
    private static final long LOCK_EXPIRE_SECONDS = 10;

    @Transactional(rollbackFor = Exception.class)
    public NumberPool allocateNumber(Long doctorId, LocalDate scheduleDate, String period) {
        DoctorSchedule schedule = findSchedule(doctorId, scheduleDate, period);
        if (schedule == null) {
            throw new BusinessException("该医生当日无排班");
        }

        String lockKey = LOCK_PREFIX + schedule.getId();
        String requestId = UUID.randomUUID().toString();

        try {
            boolean locked = redisLock.tryLock(lockKey, requestId, LOCK_EXPIRE_SECONDS);
            if (!locked) {
                throw new BusinessException("号源繁忙，请稍后重试");
            }

            NumberPool number = numberPoolMapper.selectFirstAvailable(
                    schedule.getId(), scheduleDate, period, 1);
            if (number == null) {
                throw new BusinessException("该时段号源已约满");
            }

            int rows = numberPoolMapper.deductNumberWithLock(number.getId(), number.getVersion());
            if (rows == 0) {
                throw new BusinessException("号源已被占用，请重试");
            }

            schedule.setReservedQuota(schedule.getReservedQuota() + 1);
            doctorScheduleMapper.updateById(schedule);

            return number;

        } finally {
            redisLock.unlock(lockKey, requestId);
        }
    }

    private DoctorSchedule findSchedule(Long doctorId, LocalDate scheduleDate, String period) {
        List<DoctorSchedule> schedules = doctorScheduleMapper.selectByDoctorAndDate(doctorId, scheduleDate);
        return schedules.stream()
                .filter(s -> period.equals(s.getPeriod()) && s.getStatus() == 1)
                .findFirst()
                .orElse(null);
    }

    public List<DoctorSchedule> getDoctorSchedule(Long doctorId, LocalDate date) {
        return doctorScheduleMapper.selectByDoctorAndDate(doctorId, date);
    }

    public List<DoctorSchedule> getDeptSchedule(Long deptId, LocalDate date) {
        return doctorScheduleMapper.selectByDeptAndDate(deptId, date);
    }
}
