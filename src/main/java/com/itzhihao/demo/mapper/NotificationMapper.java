package com.itzhihao.demo.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.itzhihao.demo.model.Notification;

public interface NotificationMapper {

    int insert(Notification notification);

    List<Notification> listByUser(@Param("uid") Long uid);

    int countUnread(@Param("uid") Long uid);

    int markRead(@Param("id") Long id, @Param("uid") Long uid);

    int markAllRead(@Param("uid") Long uid);
}


