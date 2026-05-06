package com.blog.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blog.entity.Role;
import com.blog.entity.User;
import com.blog.mapper.RoleMapper;
import com.blog.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleMapper roleMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleMapper roleMapper, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.roleMapper = roleMapper;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        initRoles();
        initAdminUser();
    }

    private void initRoles() {
        if (roleMapper.selectCount(null) > 0) {
            log.info("Roles already exist, skipping role initialization.");
            return;
        }
        Role superAdmin = new Role();
        superAdmin.setRoleName("超级管理员");
        superAdmin.setRoleCode("ROLE_SUPER_ADMIN");
        superAdmin.setDescription("拥有系统全部权限");
        roleMapper.insert(superAdmin);

        Role admin = new Role();
        admin.setRoleName("管理员");
        admin.setRoleCode("ROLE_ADMIN");
        admin.setDescription("拥有管理权限");
        roleMapper.insert(admin);

        Role user = new Role();
        user.setRoleName("普通用户");
        user.setRoleCode("ROLE_USER");
        user.setDescription("普通注册用户");
        roleMapper.insert(user);

        log.info("Default roles created.");
    }

    private void initAdminUser() {
        User existing = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, "admin"));
        if (existing != null) {
            log.info("Admin user already exists, skipping admin initialization.");
            return;
        }
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123456"));
        admin.setNickname("系统管理员");
        admin.setRoleId(1L);
        admin.setStatus(1);
        userMapper.insert(admin);
        log.info("Default admin user created (username: admin, password: admin123456).");
    }
}
