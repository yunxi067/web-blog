package com.itzhihao.demo.service;

import java.util.List;

import com.itzhihao.demo.model.SpaceExpandApply;
import com.itzhihao.demo.model.User;

public interface SpaceApplyService {

    void submitApply(User user, Long targetSize, String reason);

    List<SpaceExpandApply> listUserApplies(Long uid);

    List<SpaceExpandApply> listAll(String status);

    void approve(Long applyId, User reviewer, Long newSize, String remark);

    void reject(Long applyId, User reviewer, String remark);

    long getDownloadThreshold();
}


