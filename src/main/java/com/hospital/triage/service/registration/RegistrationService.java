package com.hospital.triage.service.registration;

import cn.hutool.core.util.IdUtil;
import com.hospital.triage.common.BusinessException;
import com.hospital.triage.dto.RegistrationDTO;
import com.hospital.triage.entity.registration.RegistrationRecord;
import com.hospital.triage.entity.schedule.NumberPool;
import com.hospital.triage.enums.PatientPriority;
import com.hospital.triage.mapper.registration.RegistrationRecordMapper;
import com.hospital.triage.service.queue.WaitingQueueService;
import com.hospital.triage.service.schedule.NumberPoolService;
import com.hospital.triage.service.triage.TriageRuleService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
public class RegistrationService {

    @Resource
    private RegistrationRecordMapper registrationMapper;

    @Resource
    private NumberPoolService numberPoolService;

    @Resource
    private TriageRuleService triageRuleService;

    @Resource
    private WaitingQueueService waitingQueueService;

    @Transactional(rollbackFor = Exception.class)
    public RegistrationRecord register(RegistrationDTO dto) {
        Integer priorityCode = triageRuleService.determinePriority(
                dto.getPatientAge(), dto.getIsEmergency(), dto.getIsRevisit());
        PatientPriority priority = PatientPriority.values()[priorityCode];

        NumberPool numberPool = numberPoolService.allocateNumber(
                dto.getDoctorId(), dto.getVisitDate(), dto.getPeriod());

        RegistrationRecord record = new RegistrationRecord();
        record.setRegistrationNo("REG" + IdUtil.getSnowflakeNextIdStr());
        record.setPatientName(dto.getPatientName());
        record.setPatientAge(dto.getPatientAge());
        record.setPatientGender(dto.getPatientGender());
        record.setPatientPhone(dto.getPatientPhone());
        record.setIdCardNo(dto.getIdCardNo());
        record.setDeptId(dto.getDeptId());
        record.setDoctorId(dto.getDoctorId());
        record.setRoomId(numberPool.getRoomId());
        record.setScheduleId(numberPool.getScheduleId());
        record.setNumberPoolId(numberPool.getId());
        record.setNumberCode(numberPool.getNumberCode());
        record.setDoctorLevel(dto.getDoctorLevel());
        record.setPriority(priority);
        record.setSymptomDesc(dto.getSymptomDesc());
        record.setIsEmergency(dto.getIsEmergency());
        record.setIsRevisit(dto.getIsRevisit());
        record.setVisitDate(dto.getVisitDate());
        record.setPeriod(dto.getPeriod());
        record.setRegisterTime(LocalDateTime.now());
        record.setSourceType(dto.getSourceType());
        record.setStatus(1);

        registrationMapper.insert(record);

        waitingQueueService.joinQueue(record);

        log.info("挂号成功: registrationNo={}, numberCode={}", record.getRegistrationNo(), record.getNumberCode());
        return record;
    }

    public RegistrationRecord getByRegistrationNo(String registrationNo) {
        return registrationMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<RegistrationRecord>()
                        .eq(RegistrationRecord::getRegistrationNo, registrationNo));
    }
}
