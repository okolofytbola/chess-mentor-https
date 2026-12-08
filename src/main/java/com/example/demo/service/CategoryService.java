package com.example.demo.service;

import com.example.demo.model.CategoryModel;
import java.util.List;

public interface CategoryService {
    List<CategoryModel> findAll();
    List<CategoryModel> findAll(int page, int size);
    CategoryModel findById(int id);
    List<CategoryModel> findByCategoryName(String name);
    CategoryModel addCategory(CategoryModel category);
    CategoryModel updateCategory(CategoryModel category);
    void deleteCategory(int id);
}