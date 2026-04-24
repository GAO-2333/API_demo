package com.example.API_demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.API_demo.entity.ChatRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ChatRecordMapper extends BaseMapper<ChatRecord> {
    // 基础CRUD方法已经由BaseMapper提供，不需要额外写
}