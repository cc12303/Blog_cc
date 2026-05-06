package com.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RoleForm {

    @NotBlank(message = "角色名称不能为空")
    @Size(max = 50, message = "角色名称不能超过50个字符")
    private String roleName;

    @NotBlank(message = "角色代码不能为空")
    @Size(max = 50, message = "角色代码不能超过50个字符")
    private String roleCode;

    @Size(max = 255)
    private String description;
}
