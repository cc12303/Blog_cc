package com.blog.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.blog.entity.User;

public interface UserService extends IService<User> {

    User login(String username, String password);

    boolean createUser(User user);

    boolean updateUser(User user);

    boolean deleteUser(Long id);

    Page<User> listUsers(int page, int size);

    boolean changePassword(Long userId, String oldPassword, String newPassword);

    Page<User> listUsersByRole(Long roleId, int page, int size);
}
