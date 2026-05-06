package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.entity.Post;
import com.blog.mapper.PostMapper;
import com.blog.service.PostService;
import org.springframework.stereotype.Service;

@Service
public class PostServiceImpl extends ServiceImpl<PostMapper, Post> implements PostService {

    @Override
    public Page<Post> listPublishedPosts(int page, int size) {
        Page<Post> p = new Page<>(page, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, 1)
                .orderByDesc(Post::getCreatedAt);
        return page(p, wrapper);
    }

    @Override
    public Page<Post> listUserPosts(Long userId, int page, int size) {
        Page<Post> p = new Page<>(page, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(Post::getAuthorId, userId)
                .orderByDesc(Post::getCreatedAt);
        return page(p, wrapper);
    }

    @Override
    public Page<Post> listAllPosts(int page, int size) {
        Page<Post> p = new Page<>(page, size);
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .orderByDesc(Post::getCreatedAt);
        return page(p, wrapper);
    }

    @Override
    public Post getPostDetail(Long id) {
        return getById(id);
    }

    @Override
    public boolean createPost(Post post) {
        return save(post);
    }

    @Override
    public boolean updatePost(Post post) {
        return updateById(post);
    }

    @Override
    public boolean deletePost(Long id) {
        return removeById(id);
    }
}
