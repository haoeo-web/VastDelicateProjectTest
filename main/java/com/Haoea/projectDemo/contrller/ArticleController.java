package com.Haoea.projectDemo.contrller;

import com.Haoea.projectDemo.Service.ArticleService;
import com.Haoea.projectDemo.Service.UserService;
import com.Haoea.projectDemo.pojo.ArticleDTO.articleAddDTO;
import com.Haoea.projectDemo.pojo.ArticleDTO.articleGetDTO;
import com.Haoea.projectDemo.pojo.ArticleDTO.articlePostDTO;
import com.Haoea.projectDemo.pojo.ArticleDTO.articleUpdateDTO;
import com.Haoea.projectDemo.pojo.PageBean;
import com.Haoea.projectDemo.pojo.Result;
import com.Haoea.projectDemo.pojo.User;

import com.Haoea.projectDemo.pojo.article;
import com.Haoea.projectDemo.untils.JWTUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.ibatis.annotations.Delete;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/article")
public class ArticleController {
    @Autowired
    ArticleService articleService;
    @PostMapping
    public Result<String> add(@RequestBody @Validated articleAddDTO addDTO) {
        articleService.add(addDTO);
        return Result.success();
    }
    @DeleteMapping
    public Result<String> delete(@RequestParam("id") Integer articleId){
        articleService.delete(articleId);
        return Result.success();
    }
    @PatchMapping
    public Result<String> update(@RequestBody @Validated articleUpdateDTO updateDTO) {
        articleService.update(updateDTO);
        return Result.success();
    }
    @GetMapping
    public Result<articleGetDTO> getArticle(@RequestParam("id") Integer articleId) {
        articleGetDTO getDTO=articleService.get(articleId);
        return Result.success(getDTO);
    }

    @GetMapping("/page")
    public Result<PageBean<article>> list(
        Integer pageNum,
        Integer pageSize,
        @RequestParam(required = false) String state,
        @RequestParam(value = "categoryId",required = false) Integer categoryId
    ){
        PageBean<article> pageBean=articleService.getListByPage(pageNum,pageSize,state,categoryId);
        return Result.success(pageBean);
    }

    @GetMapping("/post")
    public Result<PageBean<articlePostDTO>> getPostList(
            Integer pageNum,
            Integer pageSize,
            @RequestParam(value = "categoryId",required = false) Integer categoryId
    ){
        PageBean<articlePostDTO> postByPage = articleService.getPostByPage(pageNum, pageSize, categoryId);
        return Result.success(postByPage);
    }


    @PutMapping("/like")
    public Result likeCount(@RequestParam("id") Integer articleId) {
        articleService.likeCount(articleId);
        return Result.success();
    }
    @PutMapping("/view")
    public Result viewCount(@RequestParam("id") Integer articleId) {
        articleService.viewCount(articleId);
        return Result.success();
    }
}
