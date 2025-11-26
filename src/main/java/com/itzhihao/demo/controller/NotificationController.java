package com.itzhihao.demo.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.itzhihao.demo.model.Notification;
import com.itzhihao.demo.model.User;
import com.itzhihao.demo.service.NotificationService;
import com.itzhihao.demo.service.exception.ServiceException;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public String list(HttpSession session, Model model) {
        User user = requireLogin(session);
        List<Notification> notifications = notificationService.listUserNotifications(user.getUid());
        model.addAttribute("notifications", notifications);
        model.addAttribute("unreadCount", notificationService.countUnread(user.getUid()));
        return "notification/list";
    }

    @PostMapping("/{id}/read")
    public String markRead(@PathVariable("id") Long id, HttpSession session) {
        User user = requireLogin(session);
        notificationService.markRead(user.getUid(), id);
        return "redirect:/notifications";
    }

    @PostMapping("/read-all")
    public String markAll(HttpSession session) {
        User user = requireLogin(session);
        notificationService.markAllRead(user.getUid());
        return "redirect:/notifications";
    }

    /**
     * API接口：获取未读通知数量（用于前端轮询）
     */
    @GetMapping("/api/unread-count")
    @ResponseBody
    public ResponseEntity<java.util.Map<String, Object>> getUnreadCount(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return ResponseEntity.ok(java.util.Map.of("count", 0, "loggedIn", false));
        }
        int count = notificationService.countUnread(user.getUid());
        return ResponseEntity.ok(java.util.Map.of("count", count, "loggedIn", true));
    }

    /**
     * API接口：获取最新未读通知（用于前端轮询）
     */
    @GetMapping("/api/latest")
    @ResponseBody
    public ResponseEntity<java.util.Map<String, Object>> getLatestNotifications(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return ResponseEntity.ok(java.util.Map.of("notifications", java.util.List.of(), "loggedIn", false));
        }
        List<Notification> notifications = notificationService.listUserNotifications(user.getUid());
        // 只返回未读的前5条
        List<Notification> unread = notifications.stream()
                .filter(n -> n.getRead() == null || !n.getRead())
                .limit(5)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(java.util.Map.of(
                "notifications", unread,
                "count", notificationService.countUnread(user.getUid()),
                "loggedIn", true
        ));
    }

    private User requireLogin(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            throw new ServiceException("请先登录");
        }
        return user;
    }
}


