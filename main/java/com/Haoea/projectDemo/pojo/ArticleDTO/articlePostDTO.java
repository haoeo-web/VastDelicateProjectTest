package com.Haoea.projectDemo.pojo.ArticleDTO;

import com.Haoea.projectDemo.pojo.User;
import com.Haoea.projectDemo.pojo.article;
import com.Haoea.projectDemo.pojo.category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class articlePostDTO {
    private article article;
    private User user;
    private category category;
}
