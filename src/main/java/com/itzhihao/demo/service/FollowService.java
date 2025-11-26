package com.itzhihao.demo.service;

import java.util.List;

import com.itzhihao.demo.model.Follow;
import com.itzhihao.demo.model.User;

public interface FollowService {

    void follow(User follower, Long spaceSid);

    void unfollow(User follower, Long spaceSid);

    boolean isFollowing(Long followerUid, Long spaceSid);

    List<Follow> listMyFollows(Long followerUid);

    List<Long> listFollowerUids(Long spaceSid);
}


