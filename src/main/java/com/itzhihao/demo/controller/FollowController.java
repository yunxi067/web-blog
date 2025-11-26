package com.itzhihao.demo.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.itzhihao.demo.model.Follow;
import com.itzhihao.demo.model.User;
import com.itzhihao.demo.service.FollowService;
import com.itzhihao.demo.service.SpaceService;
import com.itzhihao.demo.service.UserService;
import com.itzhihao.demo.service.exception.ServiceException;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/follow")
public class FollowController {

    private final FollowService followService;
    private final SpaceService spaceService;
    private final UserService userService;

    public FollowController(FollowService followService, SpaceService spaceService, UserService userService) {
        this.followService = followService;
        this.spaceService = spaceService;
        this.userService = userService;
    }

    @PostMapping("/{sid}")
    public String follow(@PathVariable("sid") Long sid,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        User user = requireLogin(session);
        try {
            followService.follow(user, sid);
            redirectAttributes.addFlashAttribute("message", "关注成功");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/explore/space/" + sid;
    }

    @PostMapping("/{sid}/cancel")
    public String unfollow(@PathVariable("sid") Long sid,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        User user = requireLogin(session);
        try {
            followService.unfollow(user, sid);
            redirectAttributes.addFlashAttribute("message", "已取消关注");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/explore/space/" + sid;
    }

    @GetMapping("/my")
    public String myFollows(HttpSession session, Model model) {
        User user = requireLogin(session);
        List<Follow> follows = followService.listMyFollows(user.getUid());
        model.addAttribute("follows", follows);
        
        // 加载空间和用户信息以便展示
        java.util.Map<Long, com.itzhihao.demo.model.UserSpace> spaceMap = new java.util.HashMap<>();
        java.util.Map<Long, User> userMap = new java.util.HashMap<>();
        
        for (Follow follow : follows) {
            if (follow.getSpaceSid() != null && !spaceMap.containsKey(follow.getSpaceSid())) {
                var space = spaceService.findById(follow.getSpaceSid());
                if (space != null) {
                    spaceMap.put(follow.getSpaceSid(), space);
                    if (space.getUid() != null && !userMap.containsKey(space.getUid())) {
                        var owner = userService.findById(space.getUid());
                        if (owner != null) {
                            userMap.put(space.getUid(), owner);
                        }
                    }
                }
            }
        }
        
        model.addAttribute("spaceMap", spaceMap);
        model.addAttribute("userMap", userMap);
        return "follow/list";
    }

    private User requireLogin(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            throw new ServiceException("请先登录");
        }
        return user;
    }
}


