package com.itzhihao.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.itzhihao.demo.model.User;
import com.itzhihao.demo.service.UserService;
import com.itzhihao.demo.service.exception.ServiceException;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("user")) {
            model.addAttribute("user", new User());
        }
        return "user/register";
    }

    @PostMapping("/register")
    public String doRegister(User user,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            User registered = userService.register(user);
            session.setAttribute("loginUser", registered);
            return "redirect:/space/info";
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            user.setPassword(null);
            redirectAttributes.addFlashAttribute("user", user);
            return "redirect:/user/register";
        }
    }

    @GetMapping("/login")
    public String loginPage() {
        return "user/login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam("stuNo") String stuNo,
                          @RequestParam("password") String password,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        try {
            User loginUser = userService.login(stuNo, password);
            session.setAttribute("loginUser", loginUser);
            return "redirect:/space/info";
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            redirectAttributes.addFlashAttribute("stuNo", stuNo);
            return "redirect:/user/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/";
    }

    @GetMapping("/space")
    public String mySpace(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            return "redirect:/user/login";
        }
        return "redirect:/space/info";
    }
}


