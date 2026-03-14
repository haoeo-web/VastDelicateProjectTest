package com.Haoea.projectDemo.pojo.ArticleDTO;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.time.LocalDateTime;

@Data
public class articleUpdateDTO {
    @NotNull(message = "修改的ID不能为空")
    @Min(value = 1, message = "修改的ID必须大于0")
    private Integer id;

    @NotBlank(message = "修改的title不能为空")
    private String title;

    @NotBlank(message = "修改的content不能为空")
    private String content;

    @NotBlank(message = "修改的coverImg不能为空")
    private String coverImg;

    @NotBlank(message = "修改的state不能为空")
    @Pattern(regexp = "^(已发布|草稿)$", message = "修改的状态只能是'已发布'或'草稿'")
    private String state;

    private LocalDateTime updateTime;
}
