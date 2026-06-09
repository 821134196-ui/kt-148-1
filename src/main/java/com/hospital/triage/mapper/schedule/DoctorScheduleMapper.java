package com.hospital.triage.mapper.schedule;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.triage.entity.schedule.DoctorSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface DoctorScheduleMapper extends BaseMapper<DoctorSchedule> {

    List<DoctorSchedule> selectByDoctorAndDate(@Param("doctorId") Long doctorId,
                                                @Param("scheduleDate") LocalDate scheduleDate);

    List<DoctorSchedule> selectByDeptAndDate(@Param("deptId") Long deptId,
                                              @Param("scheduleDate") LocalDate scheduleDate);
}
