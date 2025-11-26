package com.itzhihao.demo.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itzhihao.demo.mapper.FollowMapper;
import com.itzhihao.demo.model.Follow;
import com.itzhihao.demo.model.User;
import com.itzhihao.demo.model.UserSpace;
import com.itzhihao.demo.service.FollowService;
import com.itzhihao.demo.service.SpaceService;
import com.itzhihao.demo.service.exception.ServiceException;

@Service
public class FollowServiceImpl implements FollowService {

    private final FollowMapper followMapper;
    private final SpaceService spaceService;

    public FollowServiceImpl(FollowMapper followMapper, SpaceService spaceService) {
        this.followMapper = followMapper;
        this.spaceService = spaceService;
    }

    @Override
    @Transactional
    public void follow(User follower, Long spaceSid) {
        validate(follower, spaceSid);
        if (followMapper.find(follower.getUid(), spaceSid) != null) {
            return;
        }
        Follow follow = new Follow();
        follow.setFollowerUid(follower.getUid());
        follow.setSpaceSid(spaceSid);
        follow.setCreatedAt(LocalDateTime.now());
        followMapper.insert(follow);
    }

    @Override
    @Transactional
    public void unfollow(User follower, Long spaceSid) {
        validate(follower, spaceSid);
        followMapper.delete(follower.getUid(), spaceSid);
    }

    @Override
    public boolean isFollowing(Long followerUid, Long spaceSid) {
        if (followerUid == null || spaceSid == null) {
            return false;
        }
        return followMapper.find(followerUid, spaceSid) != null;
    }

    @Override
    public List<Follow> listMyFollows(Long followerUid) {
        if (followerUid == null) {
            return List.of();
        }
        return followMapper.listByFollower(followerUid);
    }

    @Override
    public List<Long> listFollowerUids(Long spaceSid) {
        return followMapper.listFollowerUids(spaceSid);
    }

    private void validate(User follower, Long spaceSid) {
        if (follower == null || !"ACTIVE".equals(follower.getStatus())) {
            throw new ServiceException("账号不可用");
        }
        UserSpace space = spaceService.findById(spaceSid);
        if (space == null) {
            throw new ServiceException("空间不存在");
        }
        if (space.getUid().equals(follower.getUid())) {
            throw new ServiceException("无法关注自己的空间");
        }
    }
}


