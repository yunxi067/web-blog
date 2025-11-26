package com.itzhihao.demo.mapper;

import com.itzhihao.demo.model.SpaceExpandApply;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SpaceApplyMapper {

    int insert(SpaceExpandApply apply);

    List<SpaceExpandApply> listByUser(@Param("uid") Long uid);

    List<SpaceExpandApply> listAll(@Param("status") String status);

    SpaceExpandApply findById(@Param("applyId") Long applyId);

    int updateAuditInfo(SpaceExpandApply apply);
}



