package com.itzhihao.demo.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.itzhihao.demo.model.SpaceFile;

public interface FileMapper {

    int insertFile(SpaceFile file);

    SpaceFile findById(@Param("fid") Long fid);

    List<SpaceFile> listBySpace(@Param("sid") Long sid,
                                @Param("category") String category,
                                @Param("subCategory") String subCategory);

    int updateStatus(@Param("fid") Long fid, @Param("status") String status);

    int updateCategories(@Param("fid") Long fid,
                         @Param("category") String category,
                         @Param("subCategory") String subCategory);

    int updateFileName(@Param("fid") Long fid, @Param("fileName") String fileName);

    int incrementDownloadCount(@Param("fid") Long fid);

    java.util.List<SpaceFile> listAll();

    java.util.List<SpaceFile> listPublicByType(@Param("typePrefix") String typePrefix,
                                               @Param("limit") int limit);

    java.util.List<SpaceFile> listPublicBySpace(@Param("sid") Long sid,
                                                @Param("limit") Integer limit);

    java.util.List<SpaceFile> listAllPublicFiles(@Param("limit") Integer limit);
}


