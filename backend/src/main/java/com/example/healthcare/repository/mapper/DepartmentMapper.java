package com.example.healthcare.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.healthcare.entity.Department;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {
}
