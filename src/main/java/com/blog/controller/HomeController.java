package com.blog.controller;

import com.blog.service.PostService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final PostService postService;

    public HomeController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        Object authError = session.getAttribute("authError");
        if (authError != null) {
            model.addAttribute("error", authError);
            session.removeAttribute("authError");
        }
        model.addAttribute("featuredPosts", postService.listPublishedPosts(1, 6));
        return "index";
    }
}
