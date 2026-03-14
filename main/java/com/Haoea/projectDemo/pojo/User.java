package com.Haoea.projectDemo.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NonNull;

import java.time.LocalDateTime;

@Data
public class User {
//    @NotNull
    @Min(1)
    private Integer id;
    private String username;
    @JsonIgnore
    private String password;

//    实体类参数不匹配返回MethodArgumentNotValidException报错
    @NotBlank
    @Pattern(regexp = "^\\S{1,10}$")
    private String nickname;

    @NotBlank
    @Email
    private String email;
    private String userPic;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;


}
