package com.Haoea.projectDemo.pojo.Comment;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

@Data
public class Comment {
    private Integer id;
    private Integer articleId;
    private String content;
    private Integer userId;
    private Integer parentId;
    private Integer replyCount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:SS")
    private String createTime;
}
