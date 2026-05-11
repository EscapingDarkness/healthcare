package com.example.healthcare.service;

import com.example.healthcare.service.vo.DailyAppointmentStatsVO;
import com.example.healthcare.service.vo.PopularDepartmentStatsVO;
import java.util.List;

public interface AdminStatisticsService {

    List<DailyAppointmentStatsVO> dailyAppointments();

    List<PopularDepartmentStatsVO> popularDepartments();
}
