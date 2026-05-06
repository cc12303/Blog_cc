package com.blog.controller;

import com.blog.dto.LoginForm;
import com.blog.dto.UserForm;
import com.blog.entity.User;
import com.blog.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/auth/login")
    public String login(@Valid LoginForm form, BindingResult result,
                        HttpSession session, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getFieldError().getDefaultMessage());
            return "redirect:/login";
        }
        User user = userService.login(form.getUsername(), form.getPassword());
        if (user == null) {
            ra.addFlashAttribute("error", "用户名或密码错误");
            return "redirect:/login";
        }
        session.setAttribute("loginUser", user);
        if (user.getRoleId() != null && user.getRoleId() <= 2) {
            return "redirect:/admin";
        }
        return "redirect:/";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/auth/register")
    public String register(@Valid UserForm form, BindingResult result,
                           RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getFieldError().getDefaultMessage());
            return "redirect:/register";
        }
        User user = new User();
        user.setUsername(form.getUsername());
        user.setPassword(form.getPassword());
        user.setNickname(form.getNickname() != null ? form.getNickname() : form.getUsername());
        user.setEmail(form.getEmail());
        user.setRoleId(3L);  // default: regular user
        user.setStatus(1);
        if (!userService.createUser(user)) {
            ra.addFlashAttribute("error", "用户名已存在");
            return "redirect:/register";
        }
        ra.addFlashAttribute("success", "注册成功，请登录");
        return "redirect:/login";
    }

    @GetMapping("/auth/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
