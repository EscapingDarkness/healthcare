package com.example.healthcare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.healthcare.entity.AppointmentRule;
import com.example.healthcare.repository.mapper.AppointmentRuleMapper;
import com.example.healthcare.service.AppointmentRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AppointmentRuleServiceImpl implements AppointmentRuleService {

    private final AppointmentRuleMapper appointmentRuleMapper;

    @Override
    public int getIntRule(String ruleKey, int defaultValue) {
        AppointmentRule rule = appointmentRuleMapper.selectOne(new LambdaQueryWrapper<AppointmentRule>()
                .eq(AppointmentRule::getRuleKey, ruleKey)
                .eq(AppointmentRule::getEnabled, true)
                .last("LIMIT 1"));
        if (rule == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(rule.getRuleValue());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }
}
