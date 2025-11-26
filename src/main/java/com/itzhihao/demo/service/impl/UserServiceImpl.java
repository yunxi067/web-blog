package com.itzhihao.demo.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itzhihao.demo.mapper.SpaceMapper;
import com.itzhihao.demo.mapper.UserMapper;
import com.itzhihao.demo.model.User;
import com.itzhihao.demo.model.UserSpace;
import com.itzhihao.demo.service.UserService;
import com.itzhihao.demo.service.exception.ServiceException;

@Service
public class UserServiceImpl implements UserService {

    private static final long DEFAULT_SPACE_SIZE = 5L * 1024 * 1024;

    private final UserMapper userMapper;
    private final SpaceMapper spaceMapper;

    @Value("${space.root-path}")
    private String rootPath;

    public UserServiceImpl(UserMapper userMapper, SpaceMapper spaceMapper) {
        this.userMapper = userMapper;
        this.spaceMapper = spaceMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User register(User user) {
        if (user == null || user.getStuNo() == null) {
            throw new ServiceException("注册信息不完整");
        }
        if (userMapper.findByStuNo(user.getStuNo()) != null) {
            throw new ServiceException("学号已被注册");
        }

        user.setRole(user.getRole() == null ? "USER" : user.getRole());
        user.setStatus("ACTIVE");
        userMapper.insertUser(user);

        UserSpace space = buildDefaultSpace(user);
        spaceMapper.insertSpace(space);

        createPhysicalDirectory(space.getPath());
        return userMapper.findById(user.getUid());
    }

    @Override
    public User login(String stuNo, String password) {
        if (stuNo == null || password == null) {
            throw new ServiceException("学号或密码为空");
        }
        User user = userMapper.findByStuNo(stuNo);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new ServiceException("账号处于" + user.getStatus() + "状态，无法登录");
        }
        if (!password.equals(user.getPassword())) {
            throw new ServiceException("密码错误");
        }
        return user;
    }

    @Override
    public User findById(Long uid) {
        if (uid == null) {
            return null;
        }
        return userMapper.findById(uid);
    }

    @Override
    public List<User> listAllUsers() {
        return userMapper.listAll();
    }

    @Override
    @Transactional
    public void freezeUser(Long uid) {
        changeUserStatus(uid, "FROZEN");
    }

    @Override
    @Transactional
    public void unfreezeUser(Long uid) {
        changeUserStatus(uid, "ACTIVE");
    }

    private UserSpace buildDefaultSpace(User user) {
        UserSpace space = new UserSpace();
        space.setUid(user.getUid());
        space.setSname(user.getUname() + "的空间");
        String folderName = "uid_" + user.getUid();
        String fullPath = Path.of(rootPath, folderName).toString();
        space.setPath(fullPath);
        space.setSizeTotal(DEFAULT_SPACE_SIZE);
        space.setSizeUsed(0L);
        space.setStatus("ACTIVE");
        space.setVisitCount(0L);
        space.setDownloadTotal(0L);
        return space;
    }

    private void createPhysicalDirectory(String dirPath) {
        try {
            Files.createDirectories(Path.of(dirPath));
        } catch (IOException e) {
            throw new ServiceException("创建用户空间目录失败：" + dirPath, e);
        }
    }

    private void changeUserStatus(Long uid, String status) {
        if (uid == null) {
            throw new ServiceException("用户ID为空");
        }
        if (userMapper.updateStatus(uid, status) != 1) {
            throw new ServiceException("更新用户状态失败");
        }
    }
}


