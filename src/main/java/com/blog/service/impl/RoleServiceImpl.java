package com.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.blog.entity.Role;
import com.blog.mapper.RoleMapper;
import com.blog.service.RoleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Override
    public List<Role> listAll() {
        return list(new LambdaQueryWrapper<Role>().orderByAsc(Role::getId));
    }

    @Override
    public boolean createRole(Role role) {
        if (exists(new LambdaQueryWrapper<Role>().eq(Role::getRoleCode, role.getRoleCode()))) {
            return false;
        }
        return save(role);
    }

    @Override
    public boolean updateRole(Role role) {
        Role existing = getById(role.getId());
        if (existing == null) return false;
        if (!existing.getRoleCode().equals(role.getRoleCode())) {
            if (exists(new LambdaQueryWrapper<Role>().eq(Role::getRoleCode, role.getRoleCode()))) {
                return false;
            }
        }
        return updateById(role);
    }

    @Override
    public boolean deleteRole(Long id) {
        return removeById(id);
    }
}
