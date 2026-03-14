package com.Haoea.projectDemo.contrller;

import com.Haoea.projectDemo.Service.CommentService;
import com.Haoea.projectDemo.pojo.Comment.CommentDTO;
import com.Haoea.projectDemo.pojo.Comment.CommentVO;
import com.Haoea.projectDemo.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comment")
public class CommentController {
    @Autowired
    CommentService commentService;

    @GetMapping
    public Result<List<CommentVO>> getTopComments(@RequestParam int articleId){
        List<CommentVO> topComment = commentService.getTopComment(articleId);
        return Result.success(topComment);
    }

    @GetMapping("/{parentId}")
    public Result<List<CommentVO>> getSonComments(@PathVariable("parentId") int parentId) {
        List<CommentVO> sonComment = commentService.getSonComment(parentId);
        return Result.success(sonComment);
    }

    @PostMapping
    public Result addComment(@RequestBody CommentDTO commentDTO) {

        commentService.insertComment(commentDTO);
        return Result.success();
    }
}
