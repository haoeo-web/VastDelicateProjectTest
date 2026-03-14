package com.Haoea.projectDemo.Service.Impl;

import com.Haoea.projectDemo.Mapper.PostMapper;
import com.Haoea.projectDemo.Mapper.UserMapper;
import com.Haoea.projectDemo.Service.CommentService;
import com.Haoea.projectDemo.pojo.Comment.CommentDTO;
import com.Haoea.projectDemo.pojo.Comment.CommentVO;
import com.Haoea.projectDemo.pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    PostMapper postMapper;
    @Autowired
    UserMapper userMapper;
    @Override
    public List<CommentVO> getTopComment(int articleId) {
        List<CommentDTO> allTopComment = postMapper.getAllTopComment(articleId);
        List<CommentVO> collect = allTopComment.stream()
                .map(comment -> {
                    User userById = userMapper.getUserById(comment.getUserId());
                    CommentVO build = CommentVO.builder()
                            .comment(comment)
                            .user(userById)
                            .build();
                    return build;
                }).collect(Collectors.toList());
        return collect;
    }

    @Override
    public List<CommentVO> getSonComment(int parentId) {
        List<CommentDTO> allTopComment = postMapper.getSonCommentById(parentId);
        List<CommentVO> collect = allTopComment.stream()
                .map(comment -> {
                    User userById = userMapper.getUserById(comment.getUserId());
                    CommentVO build = CommentVO.builder()
                            .comment(comment)
                            .user(userById)
                            .build();
                    return build;
                }).collect(Collectors.toList());
        return collect;
    }

    @Override
    @Transactional
    public void insertComment(CommentDTO comment) {
        Integer parentId = comment.getParentId();
        if(parentId != null){
            postMapper.replyCount(parentId);
        }
        postMapper.insertComment(comment);
    }
}
