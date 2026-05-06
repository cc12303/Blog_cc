package com.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.blog.entity.Post;

public interface PostService extends IService<Post> {

    Page<Post> listPublishedPosts(int page, int size);

    Page<Post> listUserPosts(Long userId, int page, int size);

    Page<Post> listAllPosts(int page, int size);

    Post getPostDetail(Long id);

    boolean createPost(Post post);

    boolean updatePost(Post post);

    boolean deletePost(Long id);
}
