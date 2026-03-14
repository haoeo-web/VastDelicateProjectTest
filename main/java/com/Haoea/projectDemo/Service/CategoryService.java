package com.Haoea.projectDemo.Service;

import com.Haoea.projectDemo.pojo.category;

import java.util.List;

public interface CategoryService {
    void add(category category);

    List<category> getList();

    category findById(Integer id);

    void deleteById(Integer categoryId);

    void updateCatetory(category category);

}
