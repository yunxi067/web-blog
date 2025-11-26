package com.itzhihao.demo.mapper;

import org.apache.ibatis.annotations.Param;

import com.itzhihao.demo.model.User;

public interface UserMapper {

    int insertUser(User user);

    User findByStuNo(@Param("stuNo") String stuNo);

    User findById(@Param("uid") Long uid);

    int updateStatus(@Param("uid") Long uid, @Param("status") String status);

    java.util.List<User> listAll();
}


