package com.itzhihao.demo.service;

import java.util.List;

import com.itzhihao.demo.model.User;
import com.itzhihao.demo.model.UserSpace;

public interface SpaceService {

    UserSpace findByUserId(Long uid);

    UserSpace findById(Long sid);

    void freezeSpace(Long sid);

    void unfreezeSpace(Long sid);

    void updateSizeUsed(Long sid, Long sizeUsed);

    void increaseDownloadTotal(Long sid, Long delta);

    void updateTotalSize(Long sid, Long newSize);

    List<UserSpace> listAllSpaces();

    void increaseVisitCount(Long sid, Long delta);

    List<UserSpace> listTopSpaces(int limit);

    UserSpace createDefaultSpaceForUser(User user);
}


