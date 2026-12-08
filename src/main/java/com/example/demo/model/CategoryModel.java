package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "Category")
public class CategoryModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Category")
    private Integer id;

    @Column(name = "Category_Name", unique = true, nullable = false)
    @NotBlank(message = "Название обязательно")
    @Size(max = 30, message = "Максимум 30 символов")
    private String categoryName;

    @Column(name = "Description", nullable = false)
    @NotBlank(message = "Описание обязательно")
    @Size(max = 100, message = "Максимум 100 символов")
    private String description;

    public CategoryModel() {}

    public CategoryModel(Integer id, String categoryName, String description) {
        this.id = id;
        this.categoryName = categoryName;
        this.description = description;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
