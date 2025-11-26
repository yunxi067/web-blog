package com.itzhihao.demo.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.itzhihao.demo.model.User;
import com.itzhihao.demo.model.UserSpace;
import com.itzhihao.demo.service.SpaceService;
import com.itzhihao.demo.service.UserService;
import com.itzhihao.demo.service.exception.ServiceException;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/space")
public class SpaceController {

    private final SpaceService spaceService;
    private final UserService userService;

    public SpaceController(SpaceService spaceService, UserService userService) {
        this.spaceService = spaceService;
        this.userService = userService;
    }

    @GetMapping("/info")
    public String spaceInfo(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/user/login";
        }
        UserSpace space = spaceService.findByUserId(user.getUid());
        // 如果用户没有空间，自动创建一个默认空间
        if (space == null) {
            try {
                space = spaceService.createDefaultSpaceForUser(user);
            } catch (ServiceException ex) {
                model.addAttribute("error", "创建空间失败：" + ex.getMessage());
                model.addAttribute("user", user);
                return "space/info";
            }
        }
        spaceService.increaseVisitCount(space.getSid(), 1L);
        model.addAttribute("space", space);
        model.addAttribute("user", user);
        
        // 如果是管理员，添加所有空间列表和用户信息映射
        if ("ADMIN".equals(user.getRole())) {
            List<UserSpace> allSpaces = spaceService.listAllSpaces();
            List<User> allUsers = userService.listAllUsers();
            // 创建 UID -> User 的映射，方便在 JSP 中查找用户名
            Map<Long, User> userMap = allUsers.stream()
                    .collect(Collectors.toMap(User::getUid, u -> u));
            
            model.addAttribute("allSpaces", allSpaces);
            model.addAttribute("userMap", userMap);
        }
        
        return "space/info";
    }

    @PostMapping("/freeze")
    public String freeze(@RequestParam("sid") Long sid,
                         HttpSession session,
                         RedirectAttributes attributes) {
        return changeStatus(sid, session, attributes, true);
    }

    @PostMapping("/unfreeze")
    public String unfreeze(@RequestParam("sid") Long sid,
                           HttpSession session,
                           RedirectAttributes attributes) {
        return changeStatus(sid, session, attributes, false);
    }

    private String changeStatus(Long sid,
                                HttpSession session,
                                RedirectAttributes attributes,
                                boolean freeze) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            attributes.addFlashAttribute("error", "只有管理员可以执行该操作");
            return "redirect:/space/info";
        }
        try {
            if (freeze) {
                spaceService.freezeSpace(sid);
                attributes.addFlashAttribute("message", "空间已冻结");
            } else {
                spaceService.unfreezeSpace(sid);
                attributes.addFlashAttribute("message", "空间已解冻");
            }
        } catch (ServiceException ex) {
            attributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/space/info";
    }
}


