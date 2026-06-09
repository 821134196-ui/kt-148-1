package com.hospital.triage.mapper.triage;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.triage.entity.triage.SymptomDeptRule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SymptomDeptRuleMapper extends BaseMapper<SymptomDeptRule> {

    @Select("SELECT * FROM symptom_dept_rule WHERE status = 1")
    List<SymptomDeptRule> selectAllActiveRules();

    List<SymptomDeptRule> selectByKeywordMatch(@Param("symptomText") String symptomText);
}
