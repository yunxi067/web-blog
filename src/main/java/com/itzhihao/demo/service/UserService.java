package com.itzhihao.demo.service;

import com.itzhihao.demo.model.User;

public interface UserService {

    /**
     * 注册新用户（包含空间创建）
     */
    User register(User user);

    /**
     * 登录并返回用户信息
     */
    User login(String stuNo, String password);

    User findById(Long uid);

    java.util.List<User> listAllUsers();

    void freezeUser(Long uid);

    void unfreezeUser(Long uid);
}


