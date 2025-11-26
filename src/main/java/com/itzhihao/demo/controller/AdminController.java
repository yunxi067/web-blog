package com.itzhihao.demo.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.itzhihao.demo.model.SpaceExpandApply;
import com.itzhihao.demo.model.SpaceFile;
import com.itzhihao.demo.model.User;
import com.itzhihao.demo.model.UserSpace;
import com.itzhihao.demo.service.FileService;
import com.itzhihao.demo.service.SpaceApplyService;
import com.itzhihao.demo.service.SpaceService;
import com.itzhihao.demo.service.UserService;
import com.itzhihao.demo.service.exception.ServiceException;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final SpaceApplyService spaceApplyService;
    private final UserService userService;
    private final SpaceService spaceService;
    private final FileService fileService;

    public AdminController(SpaceApplyService spaceApplyService,
                           UserService userService,
                           SpaceService spaceService,
                           FileService fileService) {
        this.spaceApplyService = spaceApplyService;
        this.userService = userService;
        this.spaceService = spaceService;
        this.fileService = fileService;
    }

    @GetMapping
    public String dashboard(@RequestParam(value = "status", required = false) String status,
                            HttpSession session,
                            Model model) {
        User admin = requireAdmin(session);
        List<SpaceExpandApply> applies = spaceApplyService.listAll(status);
        List<User> users = userService.listAllUsers();
        List<UserSpace> spaces = spaceService.listAllSpaces();
        List<SpaceFile> files = fileService.listAllFiles(admin);

        model.addAttribute("admin", admin);
        model.addAttribute("applies", applies);
        model.addAttribute("users", users);
        model.addAttribute("spaces", spaces);
        model.addAttribute("files", files);
        model.addAttribute("statusFilter", status);
        model.addAttribute("downloadThreshold", spaceApplyService.getDownloadThreshold());
        return "admin/dashboard";
    }

    @PostMapping("/apply/{id}/approve")
    public String approve(@PathVariable("id") Long applyId,
                          @RequestParam("newSizeMB") Long newSizeMB,
                          @RequestParam(value = "remark", required = false) String remark,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        User admin = requireAdmin(session);
        try {
            long newBytes = newSizeMB * 1024 * 1024;
            spaceApplyService.approve(applyId, admin, newBytes, remark);
            redirectAttributes.addFlashAttribute("message", "已通过申请");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/apply/{id}/reject")
    public String reject(@PathVariable("id") Long applyId,
                         @RequestParam(value = "remark", required = false) String remark,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        User admin = requireAdmin(session);
        try {
            spaceApplyService.reject(applyId, admin, remark);
            redirectAttributes.addFlashAttribute("message", "已驳回申请");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/user/{uid}/freeze")
    public String freezeUser(@PathVariable("uid") Long uid,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        requireAdmin(session);
        try {
            userService.freezeUser(uid);
            redirectAttributes.addFlashAttribute("message", "用户已冻结");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/user/{uid}/unfreeze")
    public String unfreezeUser(@PathVariable("uid") Long uid,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        requireAdmin(session);
        try {
            userService.unfreezeUser(uid);
            redirectAttributes.addFlashAttribute("message", "用户已解冻");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/space/{sid}/freeze")
    public String freezeSpace(@PathVariable("sid") Long sid,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        requireAdmin(session);
        try {
            spaceService.freezeSpace(sid);
            redirectAttributes.addFlashAttribute("message", "空间已冻结");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/space/{sid}/unfreeze")
    public String unfreezeSpace(@PathVariable("sid") Long sid,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        requireAdmin(session);
        try {
            spaceService.unfreezeSpace(sid);
            redirectAttributes.addFlashAttribute("message", "空间已解冻");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    private User requireAdmin(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            throw new ServiceException("请先登录");
        }
        if (!"ADMIN".equals(user.getRole())) {
            throw new ServiceException("仅管理员可访问该页面");
        }
        return user;
    }
}


