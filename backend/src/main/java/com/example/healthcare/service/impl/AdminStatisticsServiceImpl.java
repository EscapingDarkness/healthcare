package com.example.healthcare.service.impl;

import com.example.healthcare.repository.mapper.AppointmentMapper;
import com.example.healthcare.service.AdminStatisticsService;
import com.example.healthcare.service.vo.DailyAppointmentStatsVO;
import com.example.healthcare.service.vo.PopularDepartmentStatsVO;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminStatisticsServiceImpl implements AdminStatisticsService {

    private final AppointmentMapper appointmentMapper;

    @Override
    public List<DailyAppointmentStatsVO> dailyAppointments() {
        return appointmentMapper.selectDailyAppointmentStats();
    }

    @Override
    public List<PopularDepartmentStatsVO> popularDepartments() {
        return appointmentMapper.selectPopularDepartmentStats();
    }
}
