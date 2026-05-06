package com.blog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PostForm {

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题不能超过200个字符")
    private String title;

    private String content;

    @Size(max = 500, message = "摘要不能超过500个字符")
    private String summary;

    /** 0: draft, 1: published */
    private Integer status = 1;
}
