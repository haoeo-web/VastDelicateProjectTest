package com.Haoea.projectDemo.contrller;

import com.Haoea.projectDemo.Service.CategoryService;
import com.Haoea.projectDemo.pojo.Result;
import com.Haoea.projectDemo.pojo.category;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@RequestMapping("/category")
@Validated
public class CategoryController {

    @Autowired
    CategoryService categoryService;

    @PostMapping("/add")
    public Result<String> add(@Validated(category.add.class) @RequestBody category category) {
        categoryService.add(category);

        return Result.success();
    }

    @GetMapping()
    public Result<List<category>> categoriesList() {
        List<category> categoryList=categoryService.getList();
        return Result.success(categoryList);
    }

    @GetMapping("/detail")
    public Result<category> ategoryDetaile(@RequestParam @Min(value = 1,message = "最小id为1")
                                               Integer categoryId){
        category categoryDetailList=categoryService.findById(categoryId);
        return Result.success(categoryDetailList);
    }
    @DeleteMapping("/delete")
    public Result<String> deleteCategory(@RequestParam("id") Integer categoryId) {
        categoryService.deleteById(categoryId);
        return Result.success();
    }

    @PutMapping
    public Result<String> update(@Validated(category.update.class) @RequestBody category category) {
        categoryService.updateCatetory(category);
        return Result.success();
    }
}
