package com.Haoea.projectDemo.Service.Impl;

import com.Haoea.projectDemo.Mapper.ArticleMapper;
import com.Haoea.projectDemo.Mapper.CategoryMapper;
import com.Haoea.projectDemo.Mapper.UserMapper;
import com.Haoea.projectDemo.Service.ArticleService;
import com.Haoea.projectDemo.pojo.ArticleDTO.articleAddDTO;
import com.Haoea.projectDemo.pojo.ArticleDTO.articleGetDTO;
import com.Haoea.projectDemo.pojo.ArticleDTO.articlePostDTO;
import com.Haoea.projectDemo.pojo.ArticleDTO.articleUpdateDTO;
import com.Haoea.projectDemo.pojo.PageBean;

import com.Haoea.projectDemo.pojo.User;
import com.Haoea.projectDemo.pojo.article;
import com.Haoea.projectDemo.pojo.category;
import com.Haoea.projectDemo.untils.ThreadLoaclUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ArticleServiceImpl implements ArticleService {
    @Autowired
    ArticleMapper articleMapper;

    @Autowired
    UserMapper userMapper;

    @Autowired
    CategoryMapper categoryMapper;

    @Override
    public void add(articleAddDTO article) {
        article.setContent(article.getContent().replaceAll("</?p[^>]*>", ""));
        Integer userId = getUserId();
        article.setCreateUser(userId);
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.add(article);

    }

    @Override
    public void update(articleUpdateDTO article) {
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.update(article);
    }

    @Override
    public void delete(Integer id) {
        articleMapper.delete(id);
    }

    @Override
    public articleGetDTO get(Integer id) {
        articleGetDTO getDTO=articleMapper.get(id);
        return getDTO;
    }

    @Override
    public PageBean<article> getListByPage(Integer pageNum, Integer pageSize,
                                           String state, Integer categoryId) {
//        创建PageBean对象
        PageBean<article> pageBean=new PageBean<>();
        Integer userId = getUserId();
//        开启分页查询PageHelper（需导坐标）
        PageHelper.startPage(pageNum,pageSize);
//        调用Mapper
        List<article> articleList=articleMapper.findListByPage(userId,state,categoryId);

        Page<article> pa=(Page<article>) articleList;
        pageBean.setTotal(pa.getTotal());
        pageBean.setItems(pa.getResult());

        return pageBean;
    }

    public PageBean<articlePostDTO> getPostByPage(Integer pageNum,
                                                  Integer pageSize,
                                                  Integer categoryId){

        PageBean<articlePostDTO> pageBean=new PageBean<>();
//        Integer userId = getUserId();
//        开启分页查询PageHelper（需导坐标）
        PageHelper.startPage(pageNum,pageSize);
//        调用Mapper
        List<article> articleList=articleMapper.findPostByPage(categoryId);
        Page<article> pa=(Page<article>) articleList;
        pageBean.setTotal(pa.getTotal());
        List<article> result = pa.getResult();
        List<articlePostDTO> articlePostDTOList=result.stream()
                        .map(article -> {
                            article.getContent().replaceAll("</?p[^>]*>", "");
                            articlePostDTO build = articlePostDTO.builder()
                                    .article(article)
                                    .user(userMapper.getUserById(article.getCreateUser()))
                                    .category(categoryMapper.findById(article.getCategoryId()))
                                    .build();
                            return build;
                        }).collect(Collectors.toList());

        pageBean.setItems(articlePostDTOList);
        return pageBean;
    }
    @Override
    public List<article> getCommunityArticleList() {
        List<article> list = articleMapper.findAllListByState("已发布");
        return list;
    }

    @Override
    public void likeCount(Integer id) {
        articleMapper.updateLike(id);

    }

    @Override
    public void viewCount(Integer id) {
        articleMapper.updateView(id);
    }


    private Integer getUserId(){
        Map<String,Object> map = ThreadLoaclUtil.get();
        return (Integer) map.get("id");
    }
}
