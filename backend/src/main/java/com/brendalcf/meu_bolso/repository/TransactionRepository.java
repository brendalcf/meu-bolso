package com.brendalcf.meu_bolso.repository;

import com.brendalcf.meu_bolso.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findAllByUserIdOrderByTransactionDateDescIdDesc(
            Long userId);

    List<Transaction>
        findAllByUserIdAndTransactionDateGreaterThanEqualAndTransactionDateLessThanOrderByTransactionDateDescIdDesc(
            Long userId,
            LocalDate start,
            LocalDate end);

    Optional<Transaction> findByIdAndUserId(
            Long id,
            Long userId);

    List<Transaction>
        findAllByUserIdAndStatusAndDueDateGreaterThanEqualAndDueDateLessThan(
            Long userId,
            Transaction.Status status,
            LocalDate start,
            LocalDate end);

    List<Transaction>
        findAllByUserIdAndCardIdAndStatusAndTransactionDateGreaterThanEqualAndTransactionDateLessThanEqual(
            Long userId,
            Long cardId,
            Transaction.Status status,
            LocalDate start,
            LocalDate end);

    List<Transaction>
        findAllByUserIdAndStatusAndTypeOrderByDueDateAsc(
            Long userId,
            Transaction.Status status,
            Transaction.Type type);
}
