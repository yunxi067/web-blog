package com.itzhihao.demo.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.itzhihao.demo.mapper.NotificationMapper;
import com.itzhihao.demo.model.Notification;
import com.itzhihao.demo.service.NotificationService;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationMapper notificationMapper;

    public NotificationServiceImpl(NotificationMapper notificationMapper) {
        this.notificationMapper = notificationMapper;
    }

    @Override
    @Transactional
    public void createNotification(Long uid, String type, String title, String content) {
        Notification notification = new Notification();
        notification.setUid(uid);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notificationMapper.insert(notification);
    }

    @Override
    public List<Notification> listUserNotifications(Long uid) {
        return notificationMapper.listByUser(uid);
    }

    @Override
    public int countUnread(Long uid) {
        return notificationMapper.countUnread(uid);
    }

    @Override
    @Transactional
    public void markRead(Long uid, Long notificationId) {
        notificationMapper.markRead(notificationId, uid);
    }

    @Override
    @Transactional
    public void markAllRead(Long uid) {
        notificationMapper.markAllRead(uid);
    }

    @Override
    @Transactional
    public void createNotificationWithEmail(Long uid, String type, String title, String content, String userEmail) {
        // 1. 创建站内通知
        createNotification(uid, type, title, content);
        
        // 2. 模拟发送邮件（仅记录日志，不真正发送）
        if (userEmail != null && !userEmail.isBlank()) {
            String emailContent = String.format(
                "【SpaceHub 通知】\n" +
                "标题：%s\n" +
                "内容：%s\n" +
                "时间：%s\n" +
                "\n" +
                "这是一封模拟邮件，实际环境中将发送到：%s",
                title, content, LocalDateTime.now(), userEmail
            );
            
            logger.info("=== 模拟邮件发送 ===");
            logger.info("收件人: {}", userEmail);
            logger.info("主题: {}", title);
            logger.info("内容:\n{}", emailContent);
            logger.info("=== 邮件发送完成（模拟） ===");
            
            // 在实际环境中，这里可以集成真实的邮件服务，例如：
            // JavaMailSender, SendGrid, AWS SES 等
            // emailService.sendEmail(userEmail, title, emailContent);
        }
    }
}


