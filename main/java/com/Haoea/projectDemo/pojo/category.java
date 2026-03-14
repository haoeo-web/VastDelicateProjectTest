package com.Haoea.projectDemo.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class category {
    @NotNull(message = "id不能为空",groups = {update.class})
    private Integer id;
    @NotBlank(message = "categoryName不能为空",groups = {update.class, add.class})
    private String categoryName;
    @NotBlank(message = "categoryAlias不能为空",groups = {update.class, add.class})
    private String categoryAlias;
    private Integer createUser;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:SS")
    private LocalDateTime updateTime;

    public interface update{}
    public interface add{}
}
