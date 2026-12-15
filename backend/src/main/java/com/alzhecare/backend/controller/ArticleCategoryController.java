package com.alzhecare.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alzhecare.backend.dto.request.ArticleCategoryRequest;
import com.alzhecare.backend.dto.response.ArticleCategoryResponse;
import com.alzhecare.backend.service.ArticleCategoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/article-categories")
public class ArticleCategoryController {

    private final ArticleCategoryService articleCategoryService;

    public ArticleCategoryController(
            ArticleCategoryService articleCategoryService) {
        this.articleCategoryService = articleCategoryService;
    }

    @GetMapping
    public List<ArticleCategoryResponse> getAllRelations() {
        return articleCategoryService.getAllRelations();
    }

    @GetMapping("/{id}")
    public ArticleCategoryResponse getRelationById(
            @PathVariable Integer id) {
        return articleCategoryService.getRelationById(id);
    }

    @PostMapping
    public ResponseEntity<ArticleCategoryResponse> createRelation(
            @Valid @RequestBody ArticleCategoryRequest request) {

        ArticleCategoryResponse response = articleCategoryService.createRelation(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ArticleCategoryResponse updateRelation(
            @PathVariable Integer id,
            @Valid @RequestBody ArticleCategoryRequest request) {

        return articleCategoryService.updateRelation(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRelation(@PathVariable Integer id) {
        articleCategoryService.deleteRelation(id);
        return ResponseEntity.noContent().build();
    }
}