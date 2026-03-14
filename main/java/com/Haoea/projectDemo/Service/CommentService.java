package com.Haoea.projectDemo.Service;

import com.Haoea.projectDemo.pojo.Comment.CommentDTO;
import com.Haoea.projectDemo.pojo.Comment.CommentVO;

import java.util.List;

public interface CommentService {
    List<CommentVO> getTopComment(int articleId);
    List<CommentVO> getSonComment(int parentId);
    void insertComment(CommentDTO comment);
}
