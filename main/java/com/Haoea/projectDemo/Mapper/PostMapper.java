package com.Haoea.projectDemo.Mapper;

import com.Haoea.projectDemo.pojo.Comment.CommentDTO;
import com.Haoea.projectDemo.pojo.Comment.CommentVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface PostMapper {
//    @Select("select * from posts where article_id=#{articleId}")
//    PostVO getPostMsg(int articleId);

    @Insert("insert into comments (content, article_id, user_id, " +
            "parent_id, create_time) VALUES" +
            "(#{content},#{articleId},#{userId},#{parentId},now()) ")
    void insertComment(CommentDTO comment);

    //获取父评论
    @Select("select * from comments where article_id = #{articleId} and parent_id is null ORDER BY create_time DESC")
    List<CommentDTO> getAllTopComment(int articleId);

    //根据父评论id获取所有子评论
    @Select("select * from comments where parent_id = #{parentId} ORDER BY create_time DESC")
    List<CommentDTO> getSonCommentById(int parentId);

    //评论数+1
    @Update("update comments set reply_count=reply_count+1 where id = #{parentId}")
    void replyCount(int parentId);

}
