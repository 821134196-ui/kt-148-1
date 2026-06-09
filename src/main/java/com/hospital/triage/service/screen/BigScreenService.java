package com.hospital.triage.service.screen;

import com.hospital.triage.entity.queue.WaitingQueue;
import com.hospital.triage.entity.schedule.Department;
import com.hospital.triage.entity.schedule.Doctor;
import com.hospital.triage.mapper.schedule.DepartmentMapper;
import com.hospital.triage.mapper.schedule.DoctorMapper;
import com.hospital.triage.service.queue.WaitingQueueService;
import com.hospital.triage.vo.ScreenDisplayVO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class BigScreenService {

    @Resource
    private WaitingQueueService queueService;

    @Resource
    private DoctorMapper doctorMapper;

    @Resource
    private DepartmentMapper deptMapper;

    public List<ScreenDisplayVO> getDoctorScreenData(Long doctorId) {
        List<WaitingQueue> queues = queueService.getActiveQueueByDoctor(doctorId);
        Doctor doctor = doctorMapper.selectById(doctorId);
        Department dept = deptMapper.selectById(doctor != null ? doctor.getDeptId() : null);

        return queues.stream().map(q -> {
            ScreenDisplayVO vo = new ScreenDisplayVO();
            vo.setNumberCode(q.getNumberCode());
            vo.setPatientName(maskName(q.getPatientName()));
            vo.setStatus(q.getStatus());
            vo.setDoctorName(doctor != null ? doctor.getDoctorName() : "");
            vo.setDeptName(dept != null ? dept.getDeptName() : "");
            vo.setPriority(q.getPriority());
            return vo;
        }).collect(Collectors.toList());
    }

    public List<ScreenDisplayVO> getDeptScreenData(Long deptId) {
        List<Doctor> doctors = doctorMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Doctor>()
                        .eq(Doctor::getDeptId, deptId));
        List<ScreenDisplayVO> result = new ArrayList<>();
        Department dept = deptMapper.selectById(deptId);

        for (Doctor doctor : doctors) {
            List<WaitingQueue> queues = queueService.getActiveQueueByDoctor(doctor.getId());
            queues.stream().limit(10).forEach(q -> {
                ScreenDisplayVO vo = new ScreenDisplayVO();
                vo.setNumberCode(q.getNumberCode());
                vo.setPatientName(maskName(q.getPatientName()));
                vo.setStatus(q.getStatus());
                vo.setDoctorName(doctor.getDoctorName());
                vo.setDeptName(dept != null ? dept.getDeptName() : "");
                vo.setRoomId(q.getRoomId());
                vo.setPriority(q.getPriority());
                result.add(vo);
            });
        }
        return result;
    }

    private String maskName(String name) {
        if (name == null || name.length() <= 1) {
            return "*";
        }
        return name.charAt(0) + "*".repeat(name.length() - 1);
    }
}
