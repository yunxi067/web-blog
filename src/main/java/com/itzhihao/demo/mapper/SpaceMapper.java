package com.itzhihao.demo.mapper;

import org.apache.ibatis.annotations.Param;

import com.itzhihao.demo.model.UserSpace;

public interface SpaceMapper {

    int insertSpace(UserSpace space);

    UserSpace findByUserId(@Param("uid") Long uid);

    UserSpace findById(@Param("sid") Long sid);

    int updateStatus(@Param("sid") Long sid, @Param("status") String status);

    int updateSizeUsed(@Param("sid") Long sid, @Param("sizeUsed") Long sizeUsed);

    int updateSizeTotal(@Param("sid") Long sid, @Param("sizeTotal") Long sizeTotal);

    int increaseDownloadTotal(@Param("sid") Long sid, @Param("delta") Long delta);

    int increaseVisitCount(@Param("sid") Long sid, @Param("delta") Long delta);

    java.util.List<UserSpace> listAllSpaces();

    java.util.List<UserSpace> listTopSpaces(@Param("limit") int limit);
}


