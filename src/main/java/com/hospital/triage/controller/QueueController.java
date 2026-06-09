package com.hospital.triage.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hospital.triage.common.BusinessException;
import com.hospital.triage.common.Result;
import com.hospital.triage.entity.queue.WaitingQueue;
import com.hospital.triage.mapper.queue.WaitingQueueMapper;
import com.hospital.triage.service.estimate.WaitingTimeEstimateService;
import com.hospital.triage.service.queue.WaitingQueueService;
import com.hospital.triage.vo.WaitingTimeEstimateVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/queue")
public class QueueController {

    @Resource
    private WaitingQueueService queueService;

    @Resource
    private WaitingTimeEstimateService estimateService;

    @Resource
    private WaitingQueueMapper queueMapper;

    @PostMapping("/call/{doctorId}")
    public Result<WaitingQueue> callNext(@PathVariable Long doctorId) {
        return Result.success(queueService.callNext(doctorId));
    }

    @PostMapping("/consulting/{queueId}")
    public Result<Void> markConsulting(@PathVariable Long queueId) {
        queueService.markConsulting(queueId);
        return Result.success();
    }

    @PostMapping("/complete/{queueId}")
    public Result<Void> completeConsult(@PathVariable Long queueId) {
        queueService.completeConsult(queueId);
        return Result.success();
    }

    @PostMapping("/missed/{queueId}")
    public Result<WaitingQueue> handleMissed(@PathVariable Long queueId) {
        return Result.success(queueService.handleMissed(queueId));
    }

    @GetMapping("/doctor/{doctorId}")
    public Result<List<WaitingQueue>> getDoctorQueue(@PathVariable Long doctorId) {
        return Result.success(queueService.getActiveQueueByDoctor(doctorId));
    }

    @GetMapping("/estimate/{queueId}")
    public Result<WaitingTimeEstimateVO> estimateWaitTime(@PathVariable Long queueId) {
        WaitingQueue queue = queueMapper.selectById(queueId);
        if (queue == null) {
            throw new BusinessException("队列记录不存在");
        }
        return Result.success(estimateService.estimate(queue));
    }
}
