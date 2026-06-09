package com.hospital.triage.service.triage;

import com.hospital.triage.entity.triage.SymptomDeptRule;
import com.hospital.triage.mapper.triage.SymptomDeptRuleMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TriageRuleService {

    @Resource
    private SymptomDeptRuleMapper symptomDeptRuleMapper;

    public List<SymptomDeptRule> matchDepartmentBySymptom(String symptomText) {
        if (symptomText == null || symptomText.isBlank()) {
            return Collections.emptyList();
        }

        List<SymptomDeptRule> allRules = symptomDeptRuleMapper.selectAllActiveRules();
        if (allRules.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, SymptomDeptRule> deptBestRule = new LinkedHashMap<>();

        for (SymptomDeptRule rule : allRules) {
            String[] keywords = rule.getKeyword().split(",|，|;|；|\\s+");
            int hitCount = 0;
            for (String kw : keywords) {
                if (!kw.isBlank() && symptomText.contains(kw.trim())) {
                    hitCount++;
                }
            }

            if (hitCount > 0) {
                int finalWeight = rule.getMatchWeight() * hitCount;
                rule.setMatchWeight(finalWeight);
                Long deptId = rule.getDeptId();
                if (!deptBestRule.containsKey(deptId)
                        || deptBestRule.get(deptId).getMatchWeight() < finalWeight) {
                    deptBestRule.put(deptId, rule);
                }
            }
        }

        return deptBestRule.values().stream()
                .sorted(Comparator.comparingInt(SymptomDeptRule::getMatchWeight).reversed())
                .collect(Collectors.toList());
    }

    public Integer determinePriority(Integer age, Integer isEmergency, Integer isRevisit) {
        if (isEmergency != null && isEmergency == 1) {
            return 2;
        }
        if (age != null && age >= 65) {
            return 1;
        }
        if (isRevisit != null && isRevisit == 1) {
            return 3;
        }
        return 0;
    }
}
