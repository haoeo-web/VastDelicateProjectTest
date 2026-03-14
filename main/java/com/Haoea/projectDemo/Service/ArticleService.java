package com.Haoea.projectDemo.Service;

import com.Haoea.projectDemo.pojo.ArticleDTO.articleAddDTO;
import com.Haoea.projectDemo.pojo.ArticleDTO.articleGetDTO;
import com.Haoea.projectDemo.pojo.ArticleDTO.articlePostDTO;
import com.Haoea.projectDemo.pojo.ArticleDTO.articleUpdateDTO;
import com.Haoea.projectDemo.pojo.PageBean;
import com.Haoea.projectDemo.pojo.VO.ArticleCommunityVO;

import com.Haoea.projectDemo.pojo.article;

import java.util.List;

public interface ArticleService {
    public void add(articleAddDTO article);
    public void update(articleUpdateDTO article);
    public void delete(Integer id);
    public articleGetDTO get(Integer id);

    PageBean<article> getListByPage(Integer pageNum,
                                    Integer pageSize,
                                    String state,
                                    Integer id);

    public List<article> getCommunityArticleList();

    public PageBean<articlePostDTO> getPostByPage(Integer pageNum,
                                                  Integer pageSize,
                                                  Integer categoryId);
    public void likeCount(Integer id);
    public void viewCount(Integer id);

}
