package com.alzhecare.backend.config;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.alzhecare.backend.model.Article;
import com.alzhecare.backend.model.ArticleCategory;
import com.alzhecare.backend.model.Category;
import com.alzhecare.backend.repository.ArticleCategoryRepository;
import com.alzhecare.backend.repository.ArticleRepository;
import com.alzhecare.backend.repository.CategoryRepository;

@Component
public class InitialDataInitializer implements ApplicationRunner {

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;
    private final ArticleCategoryRepository articleCategoryRepository;

    public InitialDataInitializer(
            ArticleRepository articleRepository,
            CategoryRepository categoryRepository,
            ArticleCategoryRepository articleCategoryRepository) {
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
        this.articleCategoryRepository = articleCategoryRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        // No insertar datos si alguna de las tablas ya contiene registros.
        if (articleRepository.count() > 0
                || categoryRepository.count() > 0
                || articleCategoryRepository.count() > 0) {
            return;
        }

        // 1. Crear categorías.
        List<Category> categories = List.of(
                createCategory("Alzheimer",
                        "Información general sobre el Alzheimer."),
                createCategory("Síntomas",
                        "Información sobre los síntomas y señales de alerta."),
                createCategory("Cuidados",
                        "Consejos y recomendaciones para el cuidado diario."),
                createCategory("Tratamientos",
                        "Información sobre tratamientos y terapias."),
                createCategory("Familiares y cuidadores",
                        "Orientación y apoyo para familiares y cuidadores."),
                createCategory("Noticias",
                        "Actualidad y novedades"));

        categoryRepository.saveAll(categories);
        categoryRepository.flush();

        Map<String, Category> categoryMap = categories.stream()
                .collect(Collectors.toMap(
                        Category::getNombre,
                        Function.identity()));

        // 2. Crear artículos.
        List<Article> articles = List.of(
                createArticle(
                        "¿Qué es la enfermedad de Alzheimer?",
                        "La enfermedad de Alzheimer es un trastorno neurológico progresivo que afecta a la memoria, el pensamiento y el comportamiento. Conocer sus características permite comprender mejor las necesidades de las personas que conviven con ella.",
                        "AlzheCare"),
                createArticle(
                        "Primeros síntomas del Alzheimer",
                        "Entre los primeros síntomas pueden aparecer problemas de memoria reciente, dificultades para realizar tareas habituales, desorientación y cambios en el estado de ánimo. Reconocer estas señales puede facilitar una detección temprana.",
                        "AlzheCare"),
                createArticle(
                        "Consejos para cuidar a una persona con Alzheimer",
                        "Mantener rutinas, adaptar el entorno, fomentar la autonomía y utilizar una comunicación sencilla puede facilitar el cuidado diario de una persona con Alzheimer.",
                        "AlzheCare"),
                createArticle(
                        "Tratamientos y terapias para el Alzheimer",
                        "Existen tratamientos farmacológicos y terapias no farmacológicas que pueden ayudar a controlar algunos síntomas y mejorar la calidad de vida de las personas con Alzheimer.",
                        "AlzheCare"),
                createArticle(
                        "Novedades e investigaciones sobre el Alzheimer",
                        "La investigación sobre el Alzheimer continúa avanzando. Los estudios científicos buscan mejorar el diagnóstico, desarrollar nuevos tratamientos y comprender mejor los mecanismos de la enfermedad.",
                        "AlzheCare"));

        articleRepository.saveAll(articles);
        articleRepository.flush();

        // 3. Crear las relaciones artículo-categoría.
        Map<String, Article> articleMap = articles.stream()
                .collect(Collectors.toMap(
                        Article::getTitulo,
                        Function.identity()));

        List<ArticleCategory> relations = List.of(
                createRelation(
                        articleMap.get("¿Qué es la enfermedad de Alzheimer?"),
                        categoryMap.get("Alzheimer")),
                createRelation(
                        articleMap.get("¿Qué es la enfermedad de Alzheimer?"),
                        categoryMap.get("Noticias")),

                createRelation(
                        articleMap.get("Primeros síntomas del Alzheimer"),
                        categoryMap.get("Alzheimer")),
                createRelation(
                        articleMap.get("Primeros síntomas del Alzheimer"),
                        categoryMap.get("Síntomas")),

                createRelation(
                        articleMap.get("Consejos para cuidar a una persona con Alzheimer"),
                        categoryMap.get("Cuidados")),
                createRelation(
                        articleMap.get("Consejos para cuidar a una persona con Alzheimer"),
                        categoryMap.get("Familiares y cuidadores")),

                createRelation(
                        articleMap.get("Tratamientos y terapias para el Alzheimer"),
                        categoryMap.get("Alzheimer")),
                createRelation(
                        articleMap.get("Tratamientos y terapias para el Alzheimer"),
                        categoryMap.get("Tratamientos")),

                createRelation(
                        articleMap.get("Novedades e investigaciones sobre el Alzheimer"),
                        categoryMap.get("Alzheimer")),
                createRelation(
                        articleMap.get("Novedades e investigaciones sobre el Alzheimer"),
                        categoryMap.get("Noticias")));

        articleCategoryRepository.saveAll(relations);
    }

    private Category createCategory(String nombre, String descripcion) {
        Category category = new Category();
        category.setNombre(nombre);
        category.setDescripcion(descripcion);
        return category;
    }

    private Article createArticle(
            String titulo,
            String contenido,
            String fuente) {

        Article article = new Article();
        article.setTitulo(titulo);
        article.setContenido(contenido);
        article.setFuente(fuente);
        article.setImagen(null);

        return article;
    }

    private ArticleCategory createRelation(
            Article article,
            Category category) {

        return new ArticleCategory(article, category);
    }
}