package com.alzhecare.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.alzhecare.backend.dto.request.ArticleCategoryRequest;
import com.alzhecare.backend.dto.response.ArticleCategoryResponse;
import com.alzhecare.backend.model.Article;
import com.alzhecare.backend.model.ArticleCategory;
import com.alzhecare.backend.model.Category;
import com.alzhecare.backend.repository.ArticleCategoryRepository;
import com.alzhecare.backend.repository.ArticleRepository;
import com.alzhecare.backend.repository.CategoryRepository;

@Service
@Transactional
public class ArticleCategoryService {

    private final ArticleCategoryRepository articleCategoryRepository;
    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;

    public ArticleCategoryService(
            ArticleCategoryRepository articleCategoryRepository,
            ArticleRepository articleRepository,
            CategoryRepository categoryRepository) {

        this.articleCategoryRepository = articleCategoryRepository;
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<ArticleCategoryResponse> getAllRelations() {
        return articleCategoryRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ArticleCategoryResponse getRelationById(Integer id) {
        return toResponse(findRelation(id));
    }

    public ArticleCategoryResponse createRelation(
            ArticleCategoryRequest request) {

        Article article = findArticle(request.idArticulo());
        Category category = findCategory(request.idCategoria());

        if (articleCategoryRepository.existsByArticleIdArticuloAndCategoryIdCategoria(
                request.idArticulo(), request.idCategoria())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta relación entre artículo y categoría ya existe.");
        }

        ArticleCategory relation = new ArticleCategory(article, category);

        ArticleCategory savedRelation = articleCategoryRepository.save(relation);

        return toResponse(savedRelation);
    }

    public ArticleCategoryResponse updateRelation(
            Integer id,
            ArticleCategoryRequest request) {

        ArticleCategory relation = findRelation(id);

        Article article = findArticle(request.idArticulo());
        Category category = findCategory(request.idCategoria());

        if (articleCategoryRepository
                .existsByArticleIdArticuloAndCategoryIdCategoriaAndIdArticuloCategoriaNot(
                        request.idArticulo(),
                        request.idCategoria(),
                        id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta relación entre artículo y categoría ya existe.");
        }

        relation.setArticle(article);
        relation.setCategory(category);

        ArticleCategory updatedRelation = articleCategoryRepository.save(relation);

        return toResponse(updatedRelation);
    }

    public void deleteRelation(Integer id) {
        ArticleCategory relation = findRelation(id);
        articleCategoryRepository.delete(relation);
    }

    private ArticleCategory findRelation(Integer id) {
        return articleCategoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se ha encontrado la relación solicitada."));
    }

    private Article findArticle(Integer id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se ha encontrado el artículo indicado."));
    }

    private Category findCategory(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se ha encontrado la categoría indicada."));
    }

    private ArticleCategoryResponse toResponse(ArticleCategory relation) {
        return new ArticleCategoryResponse(
                relation.getIdArticuloCategoria(),
                relation.getArticle().getIdArticulo(),
                relation.getCategory().getIdCategoria());
    }
}