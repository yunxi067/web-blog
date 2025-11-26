package com.itzhihao.demo.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.itzhihao.demo.model.Follow;

public interface FollowMapper {

    int insert(Follow follow);

    int delete(@Param("followerUid") Long followerUid, @Param("spaceSid") Long spaceSid);

    Follow find(@Param("followerUid") Long followerUid, @Param("spaceSid") Long spaceSid);

    List<Follow> listByFollower(@Param("followerUid") Long followerUid);

    List<Long> listFollowerUids(@Param("spaceSid") Long spaceSid);
}


