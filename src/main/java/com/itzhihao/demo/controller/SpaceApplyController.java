package com.itzhihao.demo.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.itzhihao.demo.model.SpaceExpandApply;
import com.itzhihao.demo.model.User;
import com.itzhihao.demo.model.UserSpace;
import com.itzhihao.demo.service.SpaceApplyService;
import com.itzhihao.demo.service.SpaceService;
import com.itzhihao.demo.service.exception.ServiceException;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/space/apply")
public class SpaceApplyController {

    private final SpaceService spaceService;
    private final SpaceApplyService spaceApplyService;

    public SpaceApplyController(SpaceService spaceService, SpaceApplyService spaceApplyService) {
        this.spaceService = spaceService;
        this.spaceApplyService = spaceApplyService;
    }

    @GetMapping
    public String applyPage(HttpSession session, Model model) {
        User user = requireLogin(session);
        UserSpace space = spaceService.findByUserId(user.getUid());
        List<SpaceExpandApply> applies = spaceApplyService.listUserApplies(user.getUid());
        model.addAttribute("space", space);
        model.addAttribute("applies", applies);
        model.addAttribute("user", user);
        model.addAttribute("downloadThreshold", spaceApplyService.getDownloadThreshold());
        return "space/apply";
    }

    @PostMapping
    public String submitApply(@RequestParam("targetSizeMB") Long targetSizeMB,
                              @RequestParam(value = "reason", required = false) String reason,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        User user = requireLogin(session);
        try {
            long targetBytes = targetSizeMB * 1024 * 1024;
            spaceApplyService.submitApply(user, targetBytes, reason);
            redirectAttributes.addFlashAttribute("message", "扩容申请已提交，等待管理员审核");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/space/apply";
    }

    private User requireLogin(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            throw new ServiceException("请先登录");
        }
        return user;
    }
}


