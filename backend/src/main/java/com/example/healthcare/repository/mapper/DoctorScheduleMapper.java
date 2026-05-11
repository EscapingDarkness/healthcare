package com.example.healthcare.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.healthcare.entity.DoctorSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface DoctorScheduleMapper extends BaseMapper<DoctorSchedule> {

    /**
     * 原子扣减号源：并发预约时只有满足可预约且未满号的记录才会更新成功。
     */
    @Update("""
            UPDATE doctor_schedule
            SET booked_quota = booked_quota + 1,
                status = CASE WHEN booked_quota + 1 >= total_quota THEN 'FULL' ELSE status END,
                updated_at = NOW()
            WHERE id = #{id}
              AND status = 'AVAILABLE'
              AND booked_quota < total_quota
            """)
    int reserveQuota(@Param("id") Long id);

    /**
     * 取消预约后释放号源，满号排班释放后恢复为可预约。
     */
    @Update("""
            UPDATE doctor_schedule
            SET booked_quota = booked_quota - 1,
                status = CASE WHEN status = 'FULL' THEN 'AVAILABLE' ELSE status END,
                updated_at = NOW()
            WHERE id = #{id}
              AND booked_quota > 0
            """)
    int releaseQuota(@Param("id") Long id);
}
