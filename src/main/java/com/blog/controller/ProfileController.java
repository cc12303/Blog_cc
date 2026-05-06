package com.blog.controller;

import com.blog.dto.PasswordForm;
import com.blog.dto.ProfileForm;
import com.blog.entity.User;
import com.blog.interceptor.AuthInterceptor;
import com.blog.service.PostService;
import com.blog.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;
    private final PostService postService;

    public ProfileController(UserService userService, PostService postService) {
        this.userService = userService;
        this.postService = postService;
    }

    @GetMapping
    public String profile(HttpSession session, Model model) {
        Long userId = AuthInterceptor.getUserId(session);
        if (userId == null) return "redirect:/login";
        User user = userService.getById(userId);
        model.addAttribute("user", user);
        model.addAttribute("ownPosts", postService.listUserPosts(userId, 1, 10));
        return "profile";
    }

    @PostMapping
    public String updateProfile(@Valid ProfileForm form, BindingResult result,
                                HttpSession session, RedirectAttributes ra) {
        Long userId = AuthInterceptor.getUserId(session);
        if (userId == null) return "redirect:/login";
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getFieldError().getDefaultMessage());
            return "redirect:/profile";
        }
        User user = userService.getById(userId);
        user.setNickname(form.getNickname());
        user.setEmail(form.getEmail());
        userService.updateUser(user);
        session.setAttribute("loginUser", userService.getById(userId));
        ra.addFlashAttribute("success", "个人信息更新成功");
        return "redirect:/profile";
    }

    @PostMapping("/password")
    public String changePassword(@Valid PasswordForm form, BindingResult result,
                                 HttpSession session, RedirectAttributes ra) {
        Long userId = AuthInterceptor.getUserId(session);
        if (userId == null) return "redirect:/login";
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getFieldError().getDefaultMessage());
            return "redirect:/profile";
        }
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            ra.addFlashAttribute("error", "两次输入的新密码不一致");
            return "redirect:/profile";
        }
        if (!userService.changePassword(userId, form.getOldPassword(), form.getNewPassword())) {
            ra.addFlashAttribute("error", "旧密码不正确");
            return "redirect:/profile";
        }
        ra.addFlashAttribute("success", "密码修改成功");
        return "redirect:/profile";
    }
}
