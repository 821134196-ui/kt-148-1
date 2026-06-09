package com.hospital.triage.controller;

import com.hospital.triage.common.Result;
import com.hospital.triage.service.screen.BigScreenService;
import com.hospital.triage.service.stats.StatisticsService;
import com.hospital.triage.vo.ScreenDisplayVO;
import com.hospital.triage.vo.StatsVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/screen")
public class ScreenController {

    @Resource
    private BigScreenService bigScreenService;

    @Resource
    private StatisticsService statisticsService;

    @GetMapping("/doctor/{doctorId}")
    public Result<List<ScreenDisplayVO>> getDoctorScreen(@PathVariable Long doctorId) {
        return Result.success(bigScreenService.getDoctorScreenData(doctorId));
    }

    @GetMapping("/dept/{deptId}")
    public Result<List<ScreenDisplayVO>> getDeptScreen(@PathVariable Long deptId) {
        return Result.success(bigScreenService.getDeptScreenData(deptId));
    }

    @GetMapping("/stats/doctor/{doctorId}")
    public Result<StatsVO> getDoctorStats(
            @PathVariable Long doctorId,
            @RequestParam(required = false) LocalDate date) {
        if (date == null) date = LocalDate.now();
        return Result.success(statisticsService.getDoctorDailyStats(doctorId, date));
    }

    @GetMapping("/stats/dept/{deptId}")
    public Result<StatsVO> getDeptStats(
            @PathVariable Long deptId,
            @RequestParam(required = false) LocalDate date) {
        if (date == null) date = LocalDate.now();
        return Result.success(statisticsService.getDeptDailyStats(deptId, date));
    }
}
