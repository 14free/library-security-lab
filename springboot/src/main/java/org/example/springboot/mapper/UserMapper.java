package org.example.springboot.mapper;

import org.example.springboot.entity.User;

@org.apache.ibatis.annotations.Mapper
public interface UserMapper extends tk.mybatis.mapper.common.Mapper<User> {
}
