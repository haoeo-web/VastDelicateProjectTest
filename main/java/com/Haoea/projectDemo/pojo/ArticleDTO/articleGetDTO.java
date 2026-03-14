package com.Haoea.projectDemo.pojo.ArticleDTO;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class articleGetDTO {
    private Integer id;
    private String title;
    private String content;
    private String coverImg;
    private String state;
    @JsonIgnore
    private Integer categoryId;
    @JsonIgnore
    private Integer createUser;
    @JsonIgnore
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    private int viewCount;
    private int likeCount;
}
