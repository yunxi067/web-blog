package com.itzhihao.demo.service;

import java.util.List;

import com.itzhihao.demo.model.Notification;

public interface NotificationService {

    void createNotification(Long uid, String type, String title, String content);

    /**
     * 创建通知并模拟发送邮件
     * @param uid 用户ID
     * @param type 通知类型
     * @param title 标题
     * @param content 内容
     * @param userEmail 用户邮箱（用于邮件模拟）
     */
    void createNotificationWithEmail(Long uid, String type, String title, String content, String userEmail);

    List<Notification> listUserNotifications(Long uid);

    int countUnread(Long uid);

    void markRead(Long uid, Long notificationId);

    void markAllRead(Long uid);
}


