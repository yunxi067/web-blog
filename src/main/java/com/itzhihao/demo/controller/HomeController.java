package com.itzhihao.demo.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.itzhihao.demo.model.SpaceFile;
import com.itzhihao.demo.model.User;
import com.itzhihao.demo.service.FileService;
import com.itzhihao.demo.service.NotificationService;
import com.itzhihao.demo.service.SpaceService;
import com.itzhihao.demo.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/")
public class HomeController {

    private final NotificationService notificationService;
    private final FileService fileService;
    private final SpaceService spaceService;
    private final UserService userService;

    public HomeController(NotificationService notificationService,
                         FileService fileService,
                         SpaceService spaceService,
                         UserService userService) {
        this.notificationService = notificationService;
        this.fileService = fileService;
        this.spaceService = spaceService;
        this.userService = userService;
    }

    @GetMapping({"", "home"})
    public String index(@RequestParam(value = "page", defaultValue = "1") int page,
                       @RequestParam(value = "category", required = false) String category,
                       HttpSession session, Model model) {
        model.addAttribute("message", "欢迎体验支持多人协作的空间/博客平台。");
        User loginUser = (User) session.getAttribute("loginUser");
        model.addAttribute("loginUser", loginUser);
        
        if (loginUser != null) {
            model.addAttribute("unreadCount", notificationService.countUnread(loginUser.getUid()));
        }
        
        // 获取所有公开文件，每页20条
        int pageSize = 20;
        List<SpaceFile> publicFiles = fileService.listAllPublicFiles(pageSize);
        
        // 为每个文件加载所属空间和用户信息，构建展示数据
        java.util.Map<Long, com.itzhihao.demo.model.UserSpace> spaceMap = new java.util.HashMap<>();
        java.util.Map<Long, User> userMap = new java.util.HashMap<>();
        
        for (SpaceFile file : publicFiles) {
            if (!spaceMap.containsKey(file.getSid())) {
                var space = spaceService.findById(file.getSid());
                if (space != null) {
                    spaceMap.put(file.getSid(), space);
                    if (!userMap.containsKey(space.getUid())) {
                        var owner = userService.findById(space.getUid());
                        if (owner != null) {
                            userMap.put(space.getUid(), owner);
                        }
                    }
                }
            }
        }
        
        model.addAttribute("publicFiles", publicFiles);
        model.addAttribute("spaceMap", spaceMap);
        model.addAttribute("userMap", userMap);
        model.addAttribute("currentPage", page);
        model.addAttribute("category", category);
        model.addAttribute("hasMore", publicFiles.size() >= pageSize);
        
        return "home";
    }
}


