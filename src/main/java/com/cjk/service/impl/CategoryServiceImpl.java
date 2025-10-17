package com.cjk.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cjk.entity.Category;
import com.cjk.entity.Question;
import com.cjk.mapper.CategoryMapper;
import com.cjk.mapper.QuestionMapper;
import com.cjk.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Slf4j
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Autowired
    private QuestionMapper questionMapper;

    @Override
    public List<Category> getCategoryListAndCount() {
        List<Category> categoryList =baseMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByDesc(Category::getSort));

        List<Map<String,Long>> questionCountList = questionMapper.selectQuestionCountByCategory();
        Map<Long,Long> questionCountMap = questionCountList.stream().collect(Collectors.toMap(k -> k.get("category_id"), k -> k.get("count")));
        for (Category category : categoryList){
            Long id = category.getId();
            category.setCount(questionCountMap.getOrDefault(id,0L));
        }
        return categoryList;
    }

    @Override
    public List<Category> getCategoryTree() {
        List<Category> categoryList =baseMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByDesc(Category::getSort));

        List<Map<String,Long>> questionCountList = questionMapper.selectQuestionCountByCategory();
        Map<Long,Long> questionCountMap = questionCountList.stream().collect(Collectors.toMap(k -> k.get("category_id"), k -> k.get("count")));
        for (Category category : categoryList){
            Long id = category.getId();
            category.setCount(questionCountMap.getOrDefault(id,0L));
        }

        Map<Long, List<Category>> categoryMap = categoryList.stream().collect(Collectors.groupingBy(Category::getParentId));
        List<Category> parentCategoryList = categoryList.stream().filter(category -> category.getParentId() == 0).collect(Collectors.toList());
        for (Category parentCategory : parentCategoryList){
            List<Category> children = categoryMap.getOrDefault(parentCategory.getId(),new ArrayList<>());
            parentCategory.setChildren(children);
            Long childrenCount= children.stream().collect(Collectors.summingLong(Category::getCount));
            parentCategory.setCount(parentCategory.getCount()+childrenCount);
        }
        return parentCategoryList;
    }

    @Override
    public void addCategory(Category category) {
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getParentId,category.getParentId());
        queryWrapper.eq(Category::getName,category.getName());
        Long count =count(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("同级分类下已存在相同名称的分类");
        }
        save(category);
    }

    @Override
    public void updateCategory(Category category) {
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getParentId,category.getParentId());
        queryWrapper.ne(Category::getId,category.getId());
        queryWrapper.eq(Category::getName,category.getName());
        Long count =count(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("同级分类下已存在相同名称的分类");
        }
        updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        Category category = getById(id);
        if (category == null) {
            throw new RuntimeException("分类不存在");
        }
        if (category.getParentId() == 0) {
            throw new RuntimeException("不能删除一级标题");
        }
        LambdaQueryWrapper<Question> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Question::getCategoryId,id);
        Long questionCount = questionMapper.selectCount(queryWrapper);
        if (questionCount > 0) {
            throw new RuntimeException("该分类下有题目，无法删除");
        }
        removeById(id);

    }
}