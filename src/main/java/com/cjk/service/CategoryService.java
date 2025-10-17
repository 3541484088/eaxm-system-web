package com.cjk.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cjk.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {

    List<Category> getCategoryListAndCount();

    List<Category> getCategoryTree();

    void addCategory(Category category);

    void updateCategory(Category category);

    void deleteCategory(Long id);
}