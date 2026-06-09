package com.hospital.triage.controller;

import com.hospital.triage.common.Result;
import com.hospital.triage.dto.RegistrationDTO;
import com.hospital.triage.entity.registration.RegistrationRecord;
import com.hospital.triage.service.registration.RegistrationService;
import com.hospital.triage.service.triage.TriageRuleService;
import com.hospital.triage.entity.triage.SymptomDeptRule;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/registration")
public class RegistrationController {

    @Resource
    private RegistrationService registrationService;

    @Resource
    private TriageRuleService triageRuleService;

    @PostMapping("/register")
    public Result<RegistrationRecord> register(@RequestBody RegistrationDTO dto) {
        return Result.success(registrationService.register(dto));
    }

    @GetMapping("/{registrationNo}")
    public Result<RegistrationRecord> getByNo(@PathVariable String registrationNo) {
        return Result.success(registrationService.getByRegistrationNo(registrationNo));
    }

    @GetMapping("/triage/match")
    public Result<List<SymptomDeptRule>> matchDepartment(@RequestParam String symptom) {
        return Result.success(triageRuleService.matchDepartmentBySymptom(symptom));
    }
}
