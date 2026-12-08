package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "Lesson")
public class LessonModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_Lesson")
    private Integer id;

    @Column(name = "Lesson_Name", unique = true, nullable = false)
    @NotBlank(message = "Название обязательно")
    @Size(max = 50, message = "Максимум 50 символов")
    private String lessonName;

    @Column(name = "Description", nullable = false)
    @NotBlank(message = "Описание обязательно")
    @Size(max = 100, message = "Максимум 100 символов")
    private String description;

    @Column(name = "Difficulty_Level", nullable = false)
    @NotBlank(message = "Сложность обязательна")
    @Pattern(regexp = "^(Легкий|Средний|Сложный)$", message = "Допустимо: Легкий, Средний или Сложный")
    private String difficultyLevel;

    @Column(name = "Lesson_Content", nullable = false, length = 10000)
    @NotBlank(message = "Текст лекции обязателен")
    @Size(max = 10000, message = "Максимум 10000 символов")
    private String content;

    @Column(name = "Image_URL")
    @Size(max = 255, message = "Максимум 255 символов")
    @Pattern(regexp = "^(/|https?://).+$", message = "Ссылка должна начинаться с / или http(s)://")
    private String imageUrl;

    @Column(name = "Created_Date", nullable = false)
    @NotNull(message = "Дата обязательна")
    @PastOrPresent(message = "Дата не может быть в будущем")
    private LocalDate createdDate;

    @ManyToOne
    @JoinColumn(name = "ID_User", nullable = false)
    @JsonIgnoreProperties({"email", "registrationDate", "active", "roles"})
    private UserModel user;

    @ManyToOne
    @JoinColumn(name = "ID_Category", nullable = false)
    private CategoryModel category;

    public LessonModel() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getLessonName() { return lessonName; }
    public void setLessonName(String lessonName) { this.lessonName = lessonName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getDifficultyLevel() { return difficultyLevel; }
    public void setDifficultyLevel(String difficultyLevel) { this.difficultyLevel = difficultyLevel; }

    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }

    public UserModel getUser() { return user; }
    public void setUser(UserModel user) { this.user = user; }

    public CategoryModel getCategory() { return category; }
    public void setCategory(CategoryModel category) { this.category = category; }
}
