package com.Haoea.projectDemo.Mapper;

import com.Haoea.projectDemo.pojo.category;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {
    @Insert("insert into category " +
            "(category_name,category_alias,create_user,create_time,update_time) " +
            "values (#{categoryName},#{categoryAlias},#{createUser},#{createTime},#{updateTime})")
    public void add(category category);

    @Select("select * from category where create_user =#{userId}")
    List<category> getList(Integer userId);

    @Select("select * from category where id=#{cId}")
    category findById(Integer cId);

    @Delete("delete from category where id=#{categoryId}")
    void deleteById(Integer categoryId);

    @Update("update category set update_time=#{updateTime}," +
            "category_name=#{categoryName}," +
            "category_alias=#{categoryAlias}" +
            "where id = #{id}")
    void updateCatetory(category category);

}
