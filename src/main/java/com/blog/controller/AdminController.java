package com.blog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.dto.RoleForm;
import com.blog.dto.UserForm;
import com.blog.entity.Role;
import com.blog.entity.User;
import com.blog.interceptor.AuthInterceptor;
import com.blog.service.PostService;
import com.blog.service.RoleService;
import com.blog.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final RoleService roleService;
    private final PostService postService;

    public AdminController(UserService userService, RoleService roleService, PostService postService) {
        this.userService = userService;
        this.roleService = roleService;
        this.postService = postService;
    }

    // ─── Dashboard ───
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("userCount", userService.count());
        model.addAttribute("postCount", postService.count());
        model.addAttribute("recentPosts", postService.listAllPosts(1, 5));
        return "admin/dashboard";
    }

    // ─── User Management ───
    @GetMapping("/users")
    public String users(@RequestParam(defaultValue = "1") int page,
                        HttpSession session, Model model) {
        Page<User> userPage;
        if (AuthInterceptor.isSuperAdmin(session)) {
            userPage = userService.listUsers(page, 10);
        } else {
            userPage = userService.listUsersByRole(3L, page, 10);
        }
        model.addAttribute("page", userPage);
        model.addAttribute("roles", roleService.listAll());
        return "admin/users";
    }

    @PostMapping("/users")
    public String createUser(@Valid UserForm form, BindingResult result,
                             HttpSession session, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getFieldError().getDefaultMessage());
            return "redirect:/admin/users";
        }
        User user = new User();
        user.setUsername(form.getUsername());
        user.setPassword(form.getPassword());
        user.setNickname(form.getNickname());
        user.setEmail(form.getEmail());
        if (AuthInterceptor.isSuperAdmin(session)) {
            user.setRoleId(form.getRoleId());
        } else {
            user.setRoleId(3L);
        }
        user.setStatus(form.getStatus() != null ? form.getStatus() : 1);
        if (!userService.createUser(user)) {
            ra.addFlashAttribute("error", "用户名已存在");
            return "redirect:/admin/users";
        }
        ra.addFlashAttribute("success", "用户创建成功");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}")
    public String updateUser(@PathVariable Long id, @Valid UserForm form,
                             BindingResult result, HttpSession session, RedirectAttributes ra) {
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getFieldError().getDefaultMessage());
            return "redirect:/admin/users";
        }
        User user = new User();
        user.setId(id);
        user.setUsername(form.getUsername());
        if (form.getPassword() != null && !form.getPassword().isEmpty()) {
            user.setPassword(form.getPassword());
        }
        user.setNickname(form.getNickname());
        user.setEmail(form.getEmail());
        if (AuthInterceptor.isSuperAdmin(session)) {
            user.setRoleId(form.getRoleId());
        } else {
            user.setRoleId(3L);
        }
        user.setStatus(form.getStatus());
        if (!userService.updateUser(user)) {
            ra.addFlashAttribute("error", "更新失败");
            return "redirect:/admin/users";
        }
        ra.addFlashAttribute("success", "用户更新成功");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        if (!AuthInterceptor.isSuperAdmin(session)) {
            ra.addFlashAttribute("error", "仅超级管理员可删除用户");
            return "redirect:/admin/users";
        }
        if (AuthInterceptor.getUserId(session).equals(id)) {
            ra.addFlashAttribute("error", "不能删除自己");
            return "redirect:/admin/users";
        }
        userService.deleteUser(id);
        ra.addFlashAttribute("success", "用户删除成功");
        return "redirect:/admin/users";
    }

    // ─── Role Management ───
    @GetMapping("/roles")
    public String roles(HttpSession session, Model model) {
        if (!AuthInterceptor.isSuperAdmin(session)) {
            return "redirect:/admin";
        }
        model.addAttribute("roles", roleService.listAll());
        return "admin/roles";
    }

    @PostMapping("/roles")
    public String createRole(@Valid RoleForm form, BindingResult result,
                             HttpSession session, RedirectAttributes ra) {
        if (!AuthInterceptor.isSuperAdmin(session)) {
            return "redirect:/admin";
        }
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getFieldError().getDefaultMessage());
            return "redirect:/admin/roles";
        }
        Role role = new Role();
        role.setRoleName(form.getRoleName());
        role.setRoleCode(form.getRoleCode());
        role.setDescription(form.getDescription());
        if (!roleService.createRole(role)) {
            ra.addFlashAttribute("error", "角色代码已存在");
            return "redirect:/admin/roles";
        }
        ra.addFlashAttribute("success", "角色创建成功");
        return "redirect:/admin/roles";
    }

    @PostMapping("/roles/{id}")
    public String updateRole(@PathVariable Long id, @Valid RoleForm form,
                             BindingResult result, HttpSession session, RedirectAttributes ra) {
        if (!AuthInterceptor.isSuperAdmin(session)) {
            return "redirect:/admin";
        }
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getFieldError().getDefaultMessage());
            return "redirect:/admin/roles";
        }
        Role role = new Role();
        role.setId(id);
        role.setRoleName(form.getRoleName());
        role.setRoleCode(form.getRoleCode());
        role.setDescription(form.getDescription());
        if (!roleService.updateRole(role)) {
            ra.addFlashAttribute("error", "角色代码已存在");
            return "redirect:/admin/roles";
        }
        ra.addFlashAttribute("success", "角色更新成功");
        return "redirect:/admin/roles";
    }

    @PostMapping("/roles/{id}/delete")
    public String deleteRole(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        if (!AuthInterceptor.isSuperAdmin(session)) {
            ra.addFlashAttribute("error", "仅超级管理员可删除角色");
            return "redirect:/admin/roles";
        }
        if (id <= 3) {
            ra.addFlashAttribute("error", "不能删除默认角色");
            return "redirect:/admin/roles";
        }
        roleService.deleteRole(id);
        ra.addFlashAttribute("success", "角色删除成功");
        return "redirect:/admin/roles";
    }
}
