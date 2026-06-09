package com.hospital.triage.mapper.schedule;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.triage.entity.schedule.Department;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {
}
