package com.Haoea.projectDemo.Service.Impl;

import com.Haoea.projectDemo.Mapper.CategoryMapper;
import com.Haoea.projectDemo.Service.CategoryService;
import com.Haoea.projectDemo.pojo.category;
import com.Haoea.projectDemo.untils.ThreadLoaclUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    CategoryMapper categoryMapper;
    @Override
    public void add(category category) {
        Integer id= getUserId();
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        category.setCreateUser(id);
        categoryMapper.add(category);
    }

    @Override
    public List<category> getList() {
        Integer id= getUserId();
        return categoryMapper.getList(id);

    }

    //查找文章分类
    @Override
    public category findById(Integer id) {
        return categoryMapper.findById(id);
    }

    //删除文章分类
    @Override
    public void deleteById(Integer categoryId) {
        categoryMapper.deleteById(categoryId);
    }

    @Override
    public void updateCatetory(category category) {
        category.setUpdateTime(LocalDateTime.now());
        categoryMapper.updateCatetory(category);
    }

    public Integer getUserId(){
        Map<String,Object> map = ThreadLoaclUtil.get();
        return (Integer) map.get("id");
    }
}
