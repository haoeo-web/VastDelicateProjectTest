package com.Haoea.projectDemo.pojo.ArticleDTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;

@Data
public class articleAddDTO {
    @NotBlank(message = "title不能为空")
    @Pattern(regexp = "^\\S{1,10}$")
    private String title;

    @NotBlank(message = "content不能为空")
    private String content;

    @NotBlank(message = "coverImg不能为空")
    private String coverImg;

    @NotBlank(message = "state不能为空")
    @Pattern(regexp = "^(已发布|草稿)$", message = "状态只能是'已发布'或'草稿'")
    private String state;

    @NotNull(message = "分类ID不能为空")
    @Min(value = 1, message = "分类ID必须大于0")
    private Integer categoryId;

    private Integer createUser;

    @JsonFormat(pattern = "yyyy-MM-dd HH-mm-ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH-mm-ss")
    private LocalDateTime updateTime;
}
