package com.alzhecare.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.alzhecare.backend.dto.request.ArticleRequest;
import com.alzhecare.backend.dto.response.ArticleResponse;
import com.alzhecare.backend.dto.response.CategoryResponse;
import com.alzhecare.backend.model.Article;
import com.alzhecare.backend.repository.ArticleRepository;

@Service
@Transactional
public class ArticleService {

    private final ArticleRepository articleRepository;

    public ArticleService(ArticleRepository articleRepository) {
        this.articleRepository = articleRepository;
    }

    @Transactional(readOnly = true)
    public List<ArticleResponse> searchArticles(
            String search,
            List<Integer> categoryIds) {

        if (search != null) {
            search = search.trim();

            if (search.isEmpty()) {
                search = null;
            }
        }

        if (categoryIds != null && categoryIds.isEmpty()) {
            categoryIds = null;
        }

        return articleRepository.searchArticles(search, categoryIds)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ArticleResponse getArticleById(Integer id) {
        Article article = findArticle(id);
        return toResponse(article);
    }

    public ArticleResponse createArticle(ArticleRequest request) {
        Article article = new Article();

        article.setTitulo(request.titulo().trim());
        article.setContenido(request.contenido());
        article.setImagen(request.imagen());
        article.setFuente(request.fuente());

        Article savedArticle = articleRepository.save(article);

        return toResponse(savedArticle);
    }

    public ArticleResponse updateArticle(
            Integer id,
            ArticleRequest request) {

        Article article = findArticle(id);

        article.setTitulo(request.titulo().trim());
        article.setContenido(request.contenido());
        article.setImagen(request.imagen());
        article.setFuente(request.fuente());

        Article updatedArticle = articleRepository.save(article);

        return toResponse(updatedArticle);
    }

    public void deleteArticle(Integer id) {
        Article article = findArticle(id);
        articleRepository.delete(article);
    }

    private Article findArticle(Integer id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se ha encontrado el artículo solicitado."));
    }

    private ArticleResponse toResponse(Article article) {
        return new ArticleResponse(
                article.getIdArticulo(),
                article.getTitulo(),
                article.getContenido(),
                article.getImagen(),
                article.getFuente(),
                article.getFechaPublicacion(),
                article.getFechaActualizacion(),
                article.getArticleCategories()
                        .stream()
                        .map(relation -> new CategoryResponse(
                                relation.getCategory().getIdCategoria(),
                                relation.getCategory().getNombre(),
                                relation.getCategory().getDescripcion()))
                        .toList());
    }
}