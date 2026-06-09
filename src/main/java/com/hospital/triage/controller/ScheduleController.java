package com.hospital.triage.controller;

import com.hospital.triage.common.Result;
import com.hospital.triage.entity.schedule.Department;
import com.hospital.triage.entity.schedule.Doctor;
import com.hospital.triage.entity.schedule.DoctorSchedule;
import com.hospital.triage.mapper.schedule.DepartmentMapper;
import com.hospital.triage.mapper.schedule.DoctorMapper;
import com.hospital.triage.service.schedule.NumberPoolService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/schedule")
public class ScheduleController {

    @Resource
    private NumberPoolService numberPoolService;

    @Resource
    private DepartmentMapper departmentMapper;

    @Resource
    private DoctorMapper doctorMapper;

    @GetMapping("/dept/list")
    public Result<List<Department>> listDepts() {
        return Result.success(departmentMapper.selectList(null));
    }

    @GetMapping("/doctor/list/{deptId}")
    public Result<List<Doctor>> listDoctors(@PathVariable Long deptId) {
        return Result.success(doctorMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Doctor>()
                        .eq(Doctor::getDeptId, deptId)));
    }

    @GetMapping("/doctor/{doctorId}")
    public Result<List<DoctorSchedule>> getDoctorSchedule(
            @PathVariable Long doctorId,
            @RequestParam(required = false) LocalDate date) {
        if (date == null) date = LocalDate.now();
        return Result.success(numberPoolService.getDoctorSchedule(doctorId, date));
    }

    @GetMapping("/dept/{deptId}")
    public Result<List<DoctorSchedule>> getDeptSchedule(
            @PathVariable Long deptId,
            @RequestParam(required = false) LocalDate date) {
        if (date == null) date = LocalDate.now();
        return Result.success(numberPoolService.getDeptSchedule(deptId, date));
    }
}
