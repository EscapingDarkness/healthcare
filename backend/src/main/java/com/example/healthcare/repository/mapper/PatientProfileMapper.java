package com.example.healthcare.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.healthcare.entity.PatientProfile;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PatientProfileMapper extends BaseMapper<PatientProfile> {
}
