package com.Haoea.projectDemo.Mapper;

import com.Haoea.projectDemo.pojo.ArticleDTO.articleAddDTO;
import com.Haoea.projectDemo.pojo.ArticleDTO.articleGetDTO;
import com.Haoea.projectDemo.pojo.ArticleDTO.articleUpdateDTO;
import com.Haoea.projectDemo.pojo.article;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ArticleMapper {
    @Insert("insert into article " +
            "(title,content,cover_img,state,category_id,create_user,create_time,update_time)values " +
            "(#{title},#{content},#{coverImg},#{state},#{categoryId},#{createUser},#{createTime},#{updateTime})")
    void add(articleAddDTO article);

    @Select("select * from article where id=#{id}")
    articleGetDTO get(Integer id);

    @Update("update article set " +
            "title=#{title},content=#{content},cover_img=#{coverImg}," +
            "state=#{state},update_time=#{updateTime} " +
            "where id=#{id}")
    void update(articleUpdateDTO article);

    @Delete("delete from article where id=#{id}")
    void delete(Integer id);

    @Update("update article set cover_img =#{coverImg}")
    public void uploadImg(String coverImg);

    List<article> findListByPage(Integer userId, String state, Integer categoryId);

    //社区帖子分页
    List<article> findPostByPage(Integer categoryId);

    @Select("select * from article where state = #{state}")
    List<article> findAllListByState(String state);

    @Update("update article set like_count=like_count+1 where id=#{id}")
    void updateLike(int id);

    @Update("update article set view_count=view_count+1 where id=#{id}")
    void updateView(int id);


}
