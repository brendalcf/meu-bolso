package com.brendalcf.meu_bolso.repository;

import com.brendalcf.meu_bolso.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {

    List<Card> findAllByUserIdOrderByIdAsc(Long userId);

    Optional<Card> findByIdAndUserId(Long id, Long userId);

    boolean existsByIdAndUserId(Long id, Long userId);
}
