package com.queue.queuesystem.controller;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.queue.queuesystem.entity.Category;
import com.queue.queuesystem.repository.CategoryRepository;

@RestController
@RequestMapping("/api/categories")

public class CategoryController {
	private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public List<Category> getAll() {
        return categoryRepository.findAll();
    }


}
