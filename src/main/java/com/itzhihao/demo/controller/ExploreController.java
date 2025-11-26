package com.itzhihao.demo.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.itzhihao.demo.model.SpaceFile;
import com.itzhihao.demo.model.User;
import com.itzhihao.demo.model.UserSpace;
import com.itzhihao.demo.service.FileService;
import com.itzhihao.demo.service.FollowService;
import com.itzhihao.demo.service.SpaceService;
import com.itzhihao.demo.service.UserService;
import com.itzhihao.demo.service.exception.ServiceException;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/explore")
public class ExploreController {

    private final SpaceService spaceService;
    private final UserService userService;
    private final FileService fileService;
    private final FollowService followService;

    public ExploreController(SpaceService spaceService,
                             UserService userService,
                             FileService fileService,
                             FollowService followService) {
        this.spaceService = spaceService;
        this.userService = userService;
        this.fileService = fileService;
        this.followService = followService;
    }

    @GetMapping("/space/{sid}")
    public String viewSpace(@PathVariable("sid") Long sid,
                            HttpSession session,
                            Model model) {
        UserSpace space = spaceService.findById(sid);
        if (space == null) {
            throw new ServiceException("空间不存在");
        }
        spaceService.increaseVisitCount(sid, 1L);
        User owner = userService.findById(space.getUid());
        List<SpaceFile> files = fileService.listPublicFilesBySpace(sid, 20);

        User current = (User) session.getAttribute("loginUser");
        boolean canFollow = current != null && current.getUid() != null && space.getUid() != null && !current.getUid().equals(space.getUid());
        boolean following = canFollow && current != null && current.getUid() != null && followService.isFollowing(current.getUid(), sid);

        model.addAttribute("space", space);
        model.addAttribute("owner", owner);
        model.addAttribute("files", files);
        model.addAttribute("canFollow", canFollow);
        model.addAttribute("following", following);
        return "space/public";
    }
}


