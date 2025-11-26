package com.itzhihao.demo.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itzhihao.demo.mapper.SpaceMapper;
import com.itzhihao.demo.model.User;
import com.itzhihao.demo.model.UserSpace;
import com.itzhihao.demo.service.SpaceService;
import com.itzhihao.demo.service.exception.ServiceException;

@Service
public class SpaceServiceImpl implements SpaceService {

    private static final long DEFAULT_SPACE_SIZE = 5L * 1024 * 1024;

    private final SpaceMapper spaceMapper;

    @Value("${space.root-path}")
    private String rootPath;

    public SpaceServiceImpl(SpaceMapper spaceMapper) {
        this.spaceMapper = spaceMapper;
    }

    @Override
    public UserSpace findByUserId(Long uid) {
        if (uid == null) {
            return null;
        }
        return spaceMapper.findByUserId(uid);
    }

    @Override
    public UserSpace findById(Long sid) {
        if (sid == null) {
            return null;
        }
        return spaceMapper.findById(sid);
    }

    @Override
    @Transactional
    public void freezeSpace(Long sid) {
        changeStatus(sid, "FROZEN");
    }

    @Override
    @Transactional
    public void unfreezeSpace(Long sid) {
        changeStatus(sid, "ACTIVE");
    }

    @Override
    @Transactional
    public void updateSizeUsed(Long sid, Long sizeUsed) {
        if (sid == null || sizeUsed == null) {
            throw new ServiceException("更新空间容量参数错误");
        }
        if (spaceMapper.updateSizeUsed(sid, sizeUsed) != 1) {
            throw new ServiceException("更新空间容量失败");
        }
    }

    @Override
    @Transactional
    public void increaseDownloadTotal(Long sid, Long delta) {
        if (sid == null || delta == null) {
            throw new ServiceException("更新下载统计参数错误");
        }
        if (spaceMapper.increaseDownloadTotal(sid, delta) != 1) {
            throw new ServiceException("更新空间下载统计失败");
        }
    }

    @Override
    @Transactional
    public void updateTotalSize(Long sid, Long newSize) {
        if (sid == null || newSize == null) {
            throw new ServiceException("更新空间总容量参数错误");
        }
        if (spaceMapper.updateSizeTotal(sid, newSize) != 1) {
            throw new ServiceException("更新空间总容量失败");
        }
    }

    @Override
    public List<UserSpace> listAllSpaces() {
        return spaceMapper.listAllSpaces();
    }

    @Override
    @Transactional
    public void increaseVisitCount(Long sid, Long delta) {
        if (sid == null || delta == null) {
            throw new ServiceException("更新访问量参数错误");
        }
        if (spaceMapper.increaseVisitCount(sid, delta) != 1) {
            throw new ServiceException("更新空间访问量失败");
        }
    }

    @Override
    public List<UserSpace> listTopSpaces(int limit) {
        if (limit <= 0) {
            limit = 10;
        }
        return spaceMapper.listTopSpaces(limit);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserSpace createDefaultSpaceForUser(User user) {
        if (user == null || user.getUid() == null) {
            throw new ServiceException("用户信息不完整，无法创建空间");
        }
        // 检查是否已经存在空间
        UserSpace existingSpace = spaceMapper.findByUserId(user.getUid());
        if (existingSpace != null) {
            return existingSpace;
        }
        // 创建默认空间
        UserSpace space = buildDefaultSpace(user);
        spaceMapper.insertSpace(space);
        // 创建物理目录
        try {
            Files.createDirectories(Path.of(space.getPath()));
        } catch (IOException e) {
            throw new ServiceException("创建用户空间目录失败：" + space.getPath(), e);
        }
        return space;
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

    private void changeStatus(Long sid, String status) {
        if (sid == null) {
            throw new ServiceException("空间ID为空");
        }
        if (spaceMapper.updateStatus(sid, status) != 1) {
            throw new ServiceException("更新空间状态失败");
        }
    }
}


