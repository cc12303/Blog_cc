package com.blog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blog.dto.PostForm;
import com.blog.entity.Post;
import com.blog.interceptor.AuthInterceptor;
import com.blog.service.PostService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    // ─── Public ───

    @GetMapping("/posts")
    public String listPosts(@RequestParam(defaultValue = "1") int page, Model model) {
        Page<Post> postPage = postService.listPublishedPosts(page, 8);
        model.addAttribute("page", postPage);
        return "posts";
    }

    // ─── Post CRUD (all authenticated users) ───

    @GetMapping("/new")
    public String newPostPage(@RequestParam(defaultValue = "") String ref,
                              HttpSession session, Model model) {
        if (AuthInterceptor.getUserId(session) == null) return "redirect:/login";
        model.addAttribute("post", null);
        model.addAttribute("backUrl", resolveBackUrl(ref, session));
        return "editor";
    }

    @GetMapping("/posts/new")
    public String newPostPageLegacy() {
        return "redirect:/new";
    }

    @PostMapping("/posts")
    public String createPost(@Valid PostForm form, BindingResult result,
                             HttpSession session, RedirectAttributes ra) {
        if (AuthInterceptor.getUserId(session) == null) return "redirect:/login";
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getFieldError().getDefaultMessage());
            return "redirect:/new";
        }
        Post post = new Post();
        post.setTitle(form.getTitle());
        post.setContent(form.getContent());
        post.setSummary(form.getSummary());
        post.setAuthorId(AuthInterceptor.getUserId(session));
        post.setStatus(form.getStatus());
        post.setViewCount(0);
        postService.createPost(post);
        ra.addFlashAttribute("success", "文章发布成功");
        if (AuthInterceptor.isAdmin(session)) {
            return "redirect:/admin/posts";
        }
        return "redirect:/profile";
    }

    @GetMapping("/posts/{id:\\d+}/edit")
    public String editPostPage(@PathVariable Long id,
                               @RequestParam(defaultValue = "") String ref,
                               HttpSession session, Model model) {
        if (AuthInterceptor.getUserId(session) == null) return "redirect:/login";
        Post post = postService.getPostDetail(id);
        if (post == null) return "redirect:/admin/posts";
        if (!AuthInterceptor.isAdmin(session) && !post.getAuthorId().equals(AuthInterceptor.getUserId(session))) {
            return "redirect:/admin/posts";
        }
        model.addAttribute("post", post);
        model.addAttribute("backUrl", resolveBackUrl(ref, session));
        return "editor";
    }

    private String resolveBackUrl(String ref, HttpSession session) {
        if ("admin".equals(ref) && AuthInterceptor.isAdmin(session)) return "/admin/posts";
        if ("admin".equals(ref)) return "/profile";
        if ("home".equals(ref)) return "/";
        if ("posts".equals(ref)) return "/posts";
        if ("profile".equals(ref)) return "/profile";
        if (AuthInterceptor.isAdmin(session)) return "/admin/posts";
        return "/";
    }

    @PostMapping("/posts/{id:\\d+}")
    public String updatePost(@PathVariable Long id, @Valid PostForm form,
                             BindingResult result, HttpSession session, RedirectAttributes ra) {
        if (AuthInterceptor.getUserId(session) == null) return "redirect:/login";
        if (result.hasErrors()) {
            ra.addFlashAttribute("error", result.getFieldError().getDefaultMessage());
            return "redirect:/posts/" + id + "/edit";
        }
        Post post = postService.getPostDetail(id);
        if (post == null) return "redirect:/admin/posts";
        if (!AuthInterceptor.isAdmin(session) && !post.getAuthorId().equals(AuthInterceptor.getUserId(session))) {
            return "redirect:/admin/posts";
        }
        post.setTitle(form.getTitle());
        post.setContent(form.getContent());
        post.setSummary(form.getSummary());
        post.setStatus(form.getStatus());
        postService.updatePost(post);
        ra.addFlashAttribute("success", "文章更新成功");
        if (AuthInterceptor.isAdmin(session)) {
            return "redirect:/admin/posts";
        }
        return "redirect:/profile";
    }

    @PostMapping("/posts/{id:\\d+}/delete")
    public String deletePost(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        if (AuthInterceptor.getUserId(session) == null) return "redirect:/login";
        Post post = postService.getPostDetail(id);
        String fallback = AuthInterceptor.isAdmin(session) ? "/admin/posts" : "/profile";
        if (post == null) return "redirect:" + fallback;
        if (!AuthInterceptor.isAdmin(session) && !post.getAuthorId().equals(AuthInterceptor.getUserId(session))) {
            ra.addFlashAttribute("error", "权限不足");
            return "redirect:" + fallback;
        }
        postService.deletePost(id);
        ra.addFlashAttribute("success", "文章删除成功");
        if (AuthInterceptor.isAdmin(session)) {
            return "redirect:/admin/posts";
        }
        return "redirect:/profile";
    }

    // ─── Public: Post detail ───

    @GetMapping("/posts/{id:\\d+}")
    public String postDetail(@PathVariable Long id, Model model) {
        Post post = postService.getPostDetail(id);
        if (post == null || post.getStatus() == 0) {
            return "redirect:/posts";
        }
        post.setViewCount(post.getViewCount() + 1);
        postService.updateById(post);
        model.addAttribute("post", post);
        return "post-detail";
    }

    // ─── Admin: Post Management (list view) ───

    @GetMapping("/admin/posts")
    public String managePosts(@RequestParam(defaultValue = "1") int page,
                              HttpSession session, Model model) {
        Page<Post> postPage;
        if (AuthInterceptor.isAdmin(session)) {
            postPage = postService.listAllPosts(page, 10);
        } else {
            postPage = postService.listUserPosts(AuthInterceptor.getUserId(session), page, 10);
        }
        model.addAttribute("page", postPage);
        return "admin/posts";
    }

    // Legacy redirects for old /admin/posts/* CRUD URLs

    @GetMapping("/admin/posts/new")
    public String newPostPageAdminLegacy() {
        return "redirect:/new";
    }

    @PostMapping("/admin/posts")
    public String createPostLegacy(@Valid PostForm form, BindingResult result,
                                   HttpSession session, RedirectAttributes ra) {
        return createPost(form, result, session, ra);
    }

    @GetMapping("/admin/posts/{id:\\d+}/edit")
    public String editPostPageLegacy(@PathVariable Long id) {
        return "redirect:/posts/" + id + "/edit";
    }

    @PostMapping("/admin/posts/{id:\\d+}")
    public String updatePostLegacy(@PathVariable Long id, @Valid PostForm form,
                                   BindingResult result, HttpSession session, RedirectAttributes ra) {
        return updatePost(id, form, result, session, ra);
    }

    @PostMapping("/admin/posts/{id:\\d+}/delete")
    public String deletePostLegacy(@PathVariable Long id, HttpSession session, RedirectAttributes ra) {
        return deletePost(id, session, ra);
    }
}
