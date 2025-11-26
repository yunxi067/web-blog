package com.itzhihao.demo.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.itzhihao.demo.model.SpaceFile;
import com.itzhihao.demo.model.User;

public interface FileService {

    SpaceFile uploadFile(User operator,
                         MultipartFile multipartFile,
                         String category,
                         String subCategory,
                         boolean isPublic);

    List<SpaceFile> listFiles(User operator, String category, String subCategory);

    void deleteFile(User operator, Long fid);

    void renameFile(User operator, Long fid, String newName);

    void changeCategories(User operator, Long fid, String category, String subCategory);

    void freezeFile(User operator, Long fid);

    void unfreezeFile(User operator, Long fid);

    SpaceFile getFileForDownload(User operator, Long fid);

    java.util.List<SpaceFile> listAllFiles(User operator);

    java.util.List<SpaceFile> listPublicPreviewFiles(String typePrefix, int limit);

    java.util.List<SpaceFile> listPublicFilesBySpace(Long sid, Integer limit);

    SpaceFile getFileForPreview(Long fid, User operator);

    java.util.List<SpaceFile> listAllPublicFiles(Integer limit);

    void incrementDownloadCount(Long fid);
}


