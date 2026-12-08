package com.example.demo.repository;

import com.example.demo.model.CategoryModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryModel, Integer> {
    List<CategoryModel> findByCategoryNameContainingIgnoreCase(String name);
}