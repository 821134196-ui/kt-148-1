package com.hospital.triage.mapper.queue;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.triage.entity.queue.WaitingQueue;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface WaitingQueueMapper extends BaseMapper<WaitingQueue> {

    @Select("SELECT MAX(actual_order) FROM waiting_queue " +
            "WHERE doctor_id = #{doctorId} AND status IN (0,1,2) AND DATE(create_time) = CURDATE()")
    Integer selectMaxOrderByDoctor(@Param("doctorId") Long doctorId);

    List<WaitingQueue> selectActiveQueueByDoctor(@Param("doctorId") Long doctorId);

    @Update("UPDATE waiting_queue SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE waiting_queue SET actual_order = #{newOrder}, update_time = NOW() WHERE id = #{id}")
    int updateOrder(@Param("id") Long id, @Param("newOrder") Integer newOrder);

    @Select("SELECT COUNT(*) FROM waiting_queue " +
            "WHERE doctor_id = #{doctorId} AND status IN (0,1) AND actual_order < #{currentOrder}")
    int countAheadPatients(@Param("doctorId") Long doctorId, @Param("currentOrder") Integer currentOrder);

    @Select("SELECT COALESCE(AVG(consult_duration), 0) FROM waiting_queue " +
            "WHERE doctor_id = #{doctorId} AND status = 3 AND start_consult_time >= #{startTime}")
    Integer selectAvgDurationByDoctor(@Param("doctorId") Long doctorId, @Param("startTime") LocalDateTime startTime);
}
