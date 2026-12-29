package com.brendalcf.meu_bolso.service;

import com.brendalcf.meu_bolso.dto.CategoryRequest;
import com.brendalcf.meu_bolso.dto.CategoryResponse;
import com.brendalcf.meu_bolso.entity.Category;
import com.brendalcf.meu_bolso.repository.CategoryRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll(Long userId) {
        return repository.findAllByUserIdOrderByIdAsc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public CategoryResponse create(
            Long userId,
            CategoryRequest request) {

        Category category = new Category(
                userId,
                request.name().strip(),
                request.color()
        );

        return save(category);
    }

    public CategoryResponse update(
            Long userId,
            Long categoryId,
            CategoryRequest request) {

        Category category = findCategory(userId, categoryId);

        category.update(
                request.name().strip(),
                request.color()
        );

        return save(category);
    }

    public void delete(Long userId, Long categoryId) {
        Category category = findCategory(userId, categoryId);

        try {
            repository.delete(category);
            repository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Category is in use"
            );
        }
    }

    private Category findCategory(Long userId, Long categoryId) {
        return repository.findByIdAndUserId(categoryId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));
    }

    private CategoryResponse save(Category category) {
        try {
            return toResponse(repository.saveAndFlush(category));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unable to save category"
            );
        }
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getColor()
        );
    }
}
