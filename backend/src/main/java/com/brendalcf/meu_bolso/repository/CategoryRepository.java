package com.brendalcf.meu_bolso.repository;

import com.brendalcf.meu_bolso.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByUserIdOrderByIdAsc(Long userId);

    Optional<Category> findByIdAndUserId(Long id, Long userId);
}
