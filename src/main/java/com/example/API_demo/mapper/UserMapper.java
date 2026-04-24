package com.example.API_demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.API_demo.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);
}
