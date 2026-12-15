package com.alzhecare.backend.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.alzhecare.backend.dto.request.CategoryRequest;
import com.alzhecare.backend.dto.response.CategoryResponse;
import com.alzhecare.backend.model.Category;
import com.alzhecare.backend.repository.CategoryRepository;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository
                .findAll(Sort.by(Sort.Direction.ASC, "nombre"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Integer id) {
        return toResponse(findCategory(id));
    }

    public CategoryResponse createCategory(CategoryRequest request) {
        Category category = new Category();

        category.setNombre(request.nombre().trim());
        category.setDescripcion(request.descripcion());

        Category savedCategory = categoryRepository.save(category);

        return toResponse(savedCategory);
    }

    public CategoryResponse updateCategory(
            Integer id,
            CategoryRequest request) {

        Category category = findCategory(id);

        category.setNombre(request.nombre().trim());
        category.setDescripcion(request.descripcion());

        Category updatedCategory = categoryRepository.save(category);

        return toResponse(updatedCategory);
    }

    public void deleteCategory(Integer id) {
        Category category = findCategory(id);
        categoryRepository.delete(category);
    }

    private Category findCategory(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se ha encontrado la categoría solicitada."));
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getIdCategoria(),
                category.getNombre(),
                category.getDescripcion());
    }
}