package com.example.healthcare.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.healthcare.entity.Appointment;
import com.example.healthcare.service.vo.AdminAppointmentVO;
import com.example.healthcare.service.vo.AppointmentDetailVO;
import com.example.healthcare.service.vo.DailyAppointmentStatsVO;
import com.example.healthcare.service.vo.PopularDepartmentStatsVO;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AppointmentMapper extends BaseMapper<Appointment> {

    @Select("""
            SELECT a.id, a.appointment_no, a.status, a.visit_date, a.period, a.cancel_deadline,
                   p.name AS patient_name, p.id_card AS patient_id_card, p.phone AS patient_phone,
                   dep.name AS department_name, doc.name AS doctor_name, doc.title AS doctor_title
            FROM appointment a
            JOIN patient_profile p ON p.id = a.patient_id
            JOIN department dep ON dep.id = a.department_id
            JOIN doctor doc ON doc.id = a.doctor_id
            WHERE a.user_id = #{userId}
            ORDER BY a.created_at DESC
            """)
    List<AppointmentDetailVO> selectDetailsByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT a.id, a.appointment_no, a.status, a.visit_date, a.period, a.cancel_deadline,
                   p.name AS patient_name, p.id_card AS patient_id_card, p.phone AS patient_phone,
                   dep.name AS department_name, doc.name AS doctor_name, doc.title AS doctor_title
            FROM appointment a
            JOIN patient_profile p ON p.id = a.patient_id
            JOIN department dep ON dep.id = a.department_id
            JOIN doctor doc ON doc.id = a.doctor_id
            WHERE a.id = #{id}
            """)
    AppointmentDetailVO selectDetailById(@Param("id") Long id);

    @Select("""
            SELECT a.id, a.appointment_no, a.status, a.visit_date, a.period,
                   a.notification_sent, a.notification_sent_at,
                   p.name AS patient_name, p.phone AS patient_phone,
                   dep.name AS department_name, doc.name AS doctor_name
            FROM appointment a
            JOIN patient_profile p ON p.id = a.patient_id
            JOIN department dep ON dep.id = a.department_id
            JOIN doctor doc ON doc.id = a.doctor_id
            ORDER BY a.created_at DESC
            """)
    List<AdminAppointmentVO> selectAdminAppointments();

    @Select("""
            SELECT COUNT(*)
            FROM appointment
            WHERE patient_id = #{patientId}
              AND status = 'NO_SHOW'
            """)
    int countNoShowByPatientId(@Param("patientId") Long patientId);

    @Select("""
            SELECT MAX(updated_at)
            FROM appointment
            WHERE patient_id = #{patientId}
              AND status = 'NO_SHOW'
            """)
    LocalDateTime selectLatestNoShowTimeByPatientId(@Param("patientId") Long patientId);

    @Select("""
            SELECT visit_date, COUNT(*) AS appointment_count
            FROM appointment
            GROUP BY visit_date
            ORDER BY visit_date DESC
            LIMIT 14
            """)
    List<DailyAppointmentStatsVO> selectDailyAppointmentStats();

    @Select("""
            SELECT dep.id AS department_id, dep.name AS department_name, COUNT(*) AS appointment_count
            FROM appointment a
            JOIN department dep ON dep.id = a.department_id
            GROUP BY dep.id, dep.name
            ORDER BY appointment_count DESC, dep.id ASC
            LIMIT 10
            """)
    List<PopularDepartmentStatsVO> selectPopularDepartmentStats();
}
