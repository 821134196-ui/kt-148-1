package com.hospital.triage.mapper.schedule;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.triage.entity.schedule.NumberPool;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface NumberPoolMapper extends BaseMapper<NumberPool> {

    @Update("UPDATE number_pool SET status = 2, version = version + 1 " +
            "WHERE id = #{id} AND status = 1 AND version = #{version}")
    int deductNumberWithLock(@Param("id") Long id, @Param("version") Integer version);

    List<NumberPool> selectAvailableBySchedule(@Param("scheduleId") Long scheduleId,
                                                @Param("status") Integer status);

    NumberPool selectFirstAvailable(@Param("scheduleId") Long scheduleId,
                                     @Param("scheduleDate") LocalDate scheduleDate,
                                     @Param("period") String period,
                                     @Param("status") Integer status);
}
