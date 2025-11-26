package com.itzhihao.demo.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itzhihao.demo.mapper.SpaceApplyMapper;
import com.itzhihao.demo.model.SpaceExpandApply;
import com.itzhihao.demo.model.User;
import com.itzhihao.demo.model.UserSpace;
import com.itzhihao.demo.service.SpaceApplyService;
import com.itzhihao.demo.service.SpaceService;
import com.itzhihao.demo.service.exception.ServiceException;

@Service
public class SpaceApplyServiceImpl implements SpaceApplyService {

    private static final long MIN_DOWNLOAD_THRESHOLD = 3;

    private final SpaceApplyMapper spaceApplyMapper;
    private final SpaceService spaceService;

    public SpaceApplyServiceImpl(SpaceApplyMapper spaceApplyMapper, SpaceService spaceService) {
        this.spaceApplyMapper = spaceApplyMapper;
        this.spaceService = spaceService;
    }

    @Override
    @Transactional
    public void submitApply(User user, Long targetSize, String reason) {
        validateUser(user);
        if (targetSize == null || targetSize <= 0) {
            throw new ServiceException("申请容量必须大于0");
        }
        UserSpace space = spaceService.findByUserId(user.getUid());
        if (space == null) {
            space = spaceService.createDefaultSpaceForUser(user);
        }
        if (space.getDownloadTotal() == null || space.getDownloadTotal() < MIN_DOWNLOAD_THRESHOLD) {
            throw new ServiceException("下载次数不足，需达到 " + MIN_DOWNLOAD_THRESHOLD + " 次才能申请扩容");
        }
        if (targetSize <= space.getSizeTotal()) {
            throw new ServiceException("申请容量必须大于当前总容量");
        }

        SpaceExpandApply apply = new SpaceExpandApply();
        apply.setSid(space.getSid());
        apply.setUid(user.getUid());
        apply.setDownloadCount(space.getDownloadTotal() == null ? 0 : space.getDownloadTotal().intValue());
        apply.setCurrentSize(space.getSizeTotal());
        apply.setApplySize(targetSize);
        apply.setReason(reason);
        apply.setStatus("PENDING");
        apply.setCreatedAt(LocalDateTime.now());

        spaceApplyMapper.insert(apply);
    }

    @Override
    public List<SpaceExpandApply> listUserApplies(Long uid) {
        return spaceApplyMapper.listByUser(uid);
    }

    @Override
    public List<SpaceExpandApply> listAll(String status) {
        return spaceApplyMapper.listAll(status);
    }

    @Override
    @Transactional
    public void approve(Long applyId, User reviewer, Long newSize, String remark) {
        ensureAdmin(reviewer);
        SpaceExpandApply apply = spaceApplyMapper.findById(applyId);
        if (apply == null || !"PENDING".equals(apply.getStatus())) {
            throw new ServiceException("申请不存在或已处理");
        }
        if (newSize == null || newSize <= apply.getCurrentSize()) {
            throw new ServiceException("扩容后的大小必须大于当前大小");
        }

        spaceService.updateTotalSize(apply.getSid(), newSize);
        updateApplyStatus(applyId, reviewer.getUid(), "APPROVED", remark);
    }

    @Override
    @Transactional
    public void reject(Long applyId, User reviewer, String remark) {
        ensureAdmin(reviewer);
        SpaceExpandApply apply = spaceApplyMapper.findById(applyId);
        if (apply == null || !"PENDING".equals(apply.getStatus())) {
            throw new ServiceException("申请不存在或已处理");
        }
        updateApplyStatus(applyId, reviewer.getUid(), "REJECTED", remark);
    }

    @Override
    public long getDownloadThreshold() {
        return MIN_DOWNLOAD_THRESHOLD;
    }

    private void updateApplyStatus(Long applyId, Long reviewerId, String status, String remark) {
        SpaceExpandApply update = new SpaceExpandApply();
        update.setApplyId(applyId);
        update.setReviewerId(reviewerId);
        update.setStatus(status);
        update.setReviewRemark(remark);
        update.setReviewedAt(LocalDateTime.now());
        if (spaceApplyMapper.updateAuditInfo(update) != 1) {
            throw new ServiceException("更新申请状态失败");
        }
    }

    private void validateUser(User user) {
        if (user == null) {
            throw new ServiceException("请先登录");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new ServiceException("当前账号不可用");
        }
    }

    private void ensureAdmin(User reviewer) {
        if (reviewer == null || !"ADMIN".equals(reviewer.getRole())) {
            throw new ServiceException("仅管理员可操作");
        }
    }
}


