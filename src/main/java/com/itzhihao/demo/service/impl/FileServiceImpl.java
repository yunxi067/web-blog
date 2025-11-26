package com.itzhihao.demo.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.itzhihao.demo.mapper.FileMapper;
import com.itzhihao.demo.model.SpaceFile;
import com.itzhihao.demo.model.User;
import com.itzhihao.demo.model.UserSpace;
import com.itzhihao.demo.service.FileService;
import com.itzhihao.demo.service.FollowService;
import com.itzhihao.demo.service.NotificationService;
import com.itzhihao.demo.service.SpaceService;
import com.itzhihao.demo.service.UserService;
import com.itzhihao.demo.service.exception.ServiceException;

@Service
public class FileServiceImpl implements FileService {

    private static final Logger log = LoggerFactory.getLogger(FileServiceImpl.class);

    private final FileMapper fileMapper;
    private final SpaceService spaceService;
    private final FollowService followService;
    private final NotificationService notificationService;
    private final UserService userService;

    public FileServiceImpl(FileMapper fileMapper,
                           SpaceService spaceService,
                           FollowService followService,
                           NotificationService notificationService,
                           UserService userService) {
        this.fileMapper = fileMapper;
        this.spaceService = spaceService;
        this.followService = followService;
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SpaceFile uploadFile(User operator,
                                MultipartFile multipartFile,
                                String category,
                                String subCategory,
                                boolean isPublic) {
        validateOperator(operator);
        if (multipartFile == null || multipartFile.isEmpty()) {
            throw new ServiceException("请选择要上传的文件");
        }
        UserSpace space = ensureActiveSpace(operator.getUid());
        if (!"ACTIVE".equals(space.getStatus())) {
            throw new ServiceException("空间已冻结，无法上传文件");
        }

        long fileSize = multipartFile.getSize();
        long remain = space.getSizeTotal() - space.getSizeUsed();
        if (fileSize > remain) {
            throw new ServiceException("剩余空间不足，无法上传该文件");
        }

        String safeCategory = sanitize(category, "默认分类");
        String safeSubCategory = sanitize(subCategory, "未分组");

        Path targetDir = buildTargetDir(space.getPath(), safeCategory, safeSubCategory);
        String originalFilename = multipartFile.getOriginalFilename();
        String storedName = buildStoredName(originalFilename);
        Path targetFile = targetDir.resolve(storedName);
        ensureFilePathSafe(targetFile, space);

        try {
            Files.createDirectories(targetDir);
            multipartFile.transferTo(targetFile);
        } catch (IOException e) {
            throw new ServiceException("保存文件失败", e);
        }

        SpaceFile record = new SpaceFile();
        record.setSid(space.getSid());
        record.setUid(operator.getUid());
        record.setFileName(originalFilename);
        record.setStoredName(storedName);
        record.setFileType(normalizeFileType(multipartFile.getContentType()));
        record.setCategory(safeCategory);
        record.setSubCategory(safeSubCategory);
        record.setFilePath(targetFile.toString());
        record.setFileSize(fileSize);
        record.setDownloadCount(0);
        record.setStatus("NORMAL");
        record.setPublicVisible(isPublic);
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());

        fileMapper.insertFile(record);
        spaceService.updateSizeUsed(space.getSid(), space.getSizeUsed() + fileSize);
        notifyFollowers(space, record);

        log.info("用户[{}-{}]在空间sid={}上传文件: {} ({} bytes, 分类:{}/{})",
                operator.getUid(), operator.getUname(), space.getSid(), record.getFileName(), record.getFileSize(), safeCategory, safeSubCategory);
        return record;
    }

    @Override
    public List<SpaceFile> listFiles(User operator, String category, String subCategory) {
        validateOperator(operator);
        UserSpace space = ensureActiveSpace(operator.getUid());
        return fileMapper.listBySpace(space.getSid(), category, subCategory);
    }

    @Override
    @Transactional
    public void deleteFile(User operator, Long fid) {
        SpaceFile file = ensureFileOwner(operator, fid);
        if ("DELETED".equals(file.getStatus())) {
            return;
        }
        fileMapper.updateStatus(fid, "DELETED");
        UserSpace space = ensureActiveSpace(file.getUid());
        long newUsed = Math.max(0, space.getSizeUsed() - file.getFileSize());
        spaceService.updateSizeUsed(space.getSid(), newUsed);
        try {
            Files.deleteIfExists(Path.of(file.getFilePath()));
        } catch (IOException ignored) {
        }

        log.info("用户[{}-{}]删除文件 fid={}, 原名={}", operator.getUid(), operator.getUname(), fid, file.getFileName());
    }

    @Override
    @Transactional
    public void renameFile(User operator, Long fid, String newName) {
        if (newName == null || newName.isBlank()) {
            throw new ServiceException("新文件名不能为空");
        }
        ensureFileOwner(operator, fid);
        fileMapper.updateFileName(fid, newName.trim());

        log.info("用户[{}-{}]重命名文件 fid={} 为 {}", operator.getUid(), operator.getUname(), fid, newName);
    }

    @Override
    @Transactional
    public void changeCategories(User operator, Long fid, String category, String subCategory) {
        ensureFileOwner(operator, fid);
        fileMapper.updateCategories(fid, sanitize(category, "默认分类"), sanitize(subCategory, "未分组"));

        log.info("用户[{}-{}]调整文件 fid={} 分类 -> {}/{}", operator.getUid(), operator.getUname(), fid, category, subCategory);
    }

    @Override
    @Transactional
    public void freezeFile(User operator, Long fid) {
        ensureAdmin(operator);
        fileMapper.updateStatus(fid, "FROZEN");

        log.warn("管理员[{}-{}]冻结文件 fid={}", operator.getUid(), operator.getUname(), fid);
    }

    @Override
    @Transactional
    public void unfreezeFile(User operator, Long fid) {
        ensureAdmin(operator);
        fileMapper.updateStatus(fid, "NORMAL");

        log.warn("管理员[{}-{}]解冻文件 fid={}", operator.getUid(), operator.getUname(), fid);
    }

    @Override
    @Transactional
    public SpaceFile getFileForDownload(User operator, Long fid) {
        if (operator == null) {
            throw new ServiceException("请登录后再下载");
        }
        SpaceFile file = fileMapper.findById(fid);
        if (file == null || "DELETED".equals(file.getStatus())) {
            throw new ServiceException("文件不存在或已删除");
        }
        if ("FROZEN".equals(file.getStatus())) {
            throw new ServiceException("文件已被冻结，无法下载");
        }
        UserSpace ownerSpace = ensureActiveSpace(file.getUid());
        if (!"ACTIVE".equals(ownerSpace.getStatus())) {
            throw new ServiceException("所属空间已被冻结");
        }
        // 权限：文件公开或本人/管理员
        boolean isOwner = operator.getUid().equals(file.getUid());
        boolean isAdmin = "ADMIN".equals(operator.getRole());
        if (!isOwner && !isAdmin && (file.getPublicVisible() == null || !file.getPublicVisible())) {
            throw new ServiceException("您无权下载该文件");
        }

        ensureFilePathSafe(Path.of(file.getFilePath()), ownerSpace);
        fileMapper.incrementDownloadCount(fid);
        spaceService.increaseDownloadTotal(ownerSpace.getSid(), 1L);
        log.info("用户[{}-{}]下载文件 fid={}, 名称={}", operator.getUid(), operator.getUname(), fid, file.getFileName());
        return fileMapper.findById(fid);
    }

    @Override
    public List<SpaceFile> listAllFiles(User operator) {
        ensureAdmin(operator);
        return fileMapper.listAll();
    }

    @Override
    public List<SpaceFile> listPublicPreviewFiles(String typePrefix, int limit) {
        return fileMapper.listPublicByType(typePrefix, limit);
    }

    @Override
    public List<SpaceFile> listPublicFilesBySpace(Long sid, Integer limit) {
        return fileMapper.listPublicBySpace(sid, limit);
    }

    @Override
    public SpaceFile getFileForPreview(Long fid, User operator) {
        SpaceFile file = fileMapper.findById(fid);
        if (file == null || "DELETED".equals(file.getStatus())) {
            throw new ServiceException("文件不存在");
        }
        if ("FROZEN".equals(file.getStatus())) {
            throw new ServiceException("文件已被冻结，无法预览");
        }
        UserSpace ownerSpace = ensureActiveSpace(file.getUid());
        if (!"ACTIVE".equals(ownerSpace.getStatus())) {
            throw new ServiceException("所属空间已被冻结");
        }
        boolean isOwner = operator != null && operator.getUid().equals(file.getUid());
        boolean isAdmin = operator != null && "ADMIN".equals(operator.getRole());
        boolean publicVisible = file.getPublicVisible() != null && file.getPublicVisible();
        if (!publicVisible && !isOwner && !isAdmin) {
            throw new ServiceException("您无权预览该文件");
        }
        ensureFilePathSafe(Path.of(file.getFilePath()), ownerSpace);
        return file;
    }

    @Override
    public List<SpaceFile> listAllPublicFiles(Integer limit) {
        return fileMapper.listAllPublicFiles(limit);
    }

    @Override
    @Transactional
    public void incrementDownloadCount(Long fid) {
        fileMapper.incrementDownloadCount(fid);
    }

    private void validateOperator(User operator) {
        if (operator == null) {
            throw new ServiceException("请登录后再操作");
        }
        if (!"ACTIVE".equals(operator.getStatus())) {
            throw new ServiceException("当前账号状态异常，无法操作");
        }
    }

    private UserSpace ensureActiveSpace(Long uid) {
        UserSpace space = spaceService.findByUserId(uid);
        if (space == null) {
            throw new ServiceException("尚未为该用户创建空间");
        }
        return space;
    }

    private SpaceFile ensureFileOwner(User operator, Long fid) {
        validateOperator(operator);
        SpaceFile file = fileMapper.findById(fid);
        if (file == null || "DELETED".equals(file.getStatus())) {
            throw new ServiceException("文件不存在");
        }
        boolean isOwner = operator.getUid().equals(file.getUid());
        boolean isAdmin = "ADMIN".equals(operator.getRole());
        if (!isOwner && !isAdmin) {
            throw new ServiceException("无权操作该文件");
        }
        return file;
    }

    private void notifyFollowers(UserSpace space, SpaceFile file) {
        List<Long> followerUids = followService.listFollowerUids(space.getSid());
        if (followerUids == null || followerUids.isEmpty()) {
            return;
        }
        String title = space.getSname() + " 有新文件";
        String content = "新文件：" + file.getFileName();
        for (Long uid : followerUids) {
            // 获取用户信息以获取邮箱
            User follower = userService.findById(uid);
            String userEmail = follower != null ? follower.getEmail() : null;
            
            // 创建通知并模拟发送邮件
            if (userEmail != null && !userEmail.isBlank()) {
                notificationService.createNotificationWithEmail(uid, "SPACE_UPDATE", title, content, userEmail);
            } else {
                // 没有邮箱则只创建站内通知
                notificationService.createNotification(uid, "SPACE_UPDATE", title, content);
            }
        }
    }

    private void ensureFilePathSafe(Path filePath, UserSpace space) {
        if (filePath == null || space == null || space.getPath() == null) {
            throw new ServiceException("文件路径异常");
        }
        Path normalizedFile = filePath.toAbsolutePath().normalize();
        Path normalizedSpaceRoot = Path.of(space.getPath()).toAbsolutePath().normalize();
        if (!normalizedFile.startsWith(normalizedSpaceRoot)) {
            log.warn("检测到潜在的非法路径访问: file={}, spaceRoot={}", normalizedFile, normalizedSpaceRoot);
            throw new ServiceException("文件路径非法，已拒绝访问");
        }
    }

    private void ensureAdmin(User operator) {
        validateOperator(operator);
        if (!"ADMIN".equals(operator.getRole())) {
            throw new ServiceException("仅管理员可执行此操作");
        }
    }

    private String sanitize(String value, String defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        String cleaned = value.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        return cleaned.isBlank() ? defaultValue : cleaned;
    }

    private Path buildTargetDir(String rootPath, String category, String subCategory) {
        return Path.of(rootPath, category, subCategory);
    }

    private String buildStoredName(String originalName) {
        String suffix = "";
        if (originalName != null && originalName.contains(".")) {
            suffix = originalName.substring(originalName.lastIndexOf("."));
        }
        return UUID.randomUUID() + suffix;
    }

    private String normalizeFileType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return "application/octet-stream";
        }
        // 提取主类型部分（去掉参数，如 charset=utf-8）
        String mainType = contentType;
        int semicolonIndex = contentType.indexOf(';');
        if (semicolonIndex > 0) {
            mainType = contentType.substring(0, semicolonIndex).trim();
        }
        // 确保长度不超过 64 个字符（数据库列限制）
        if (mainType.length() > 64) {
            mainType = mainType.substring(0, 64);
        }
        return mainType;
    }
}


