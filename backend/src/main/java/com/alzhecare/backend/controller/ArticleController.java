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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alzhecare.backend.dto.request.ArticleRequest;
import com.alzhecare.backend.dto.response.ArticleResponse;
import com.alzhecare.backend.service.ArticleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping
    public List<ArticleResponse> searchArticles(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) List<Integer> categoryIds) {

        return articleService.searchArticles(search, categoryIds);
    }

    @GetMapping("/{id}")
    public ArticleResponse getArticleById(@PathVariable Integer id) {
        return articleService.getArticleById(id);
    }

    @PostMapping
    public ResponseEntity<ArticleResponse> createArticle(
            @Valid @RequestBody ArticleRequest request) {

        ArticleResponse response = articleService.createArticle(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ArticleResponse updateArticle(
            @PathVariable Integer id,
            @Valid @RequestBody ArticleRequest request) {

        return articleService.updateArticle(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArticle(@PathVariable Integer id) {
        articleService.deleteArticle(id);
        return ResponseEntity.noContent().build();
    }
}