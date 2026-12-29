package com.brendalcf.meu_bolso.service;

import com.brendalcf.meu_bolso.dto.TransactionRequest;
import com.brendalcf.meu_bolso.dto.TransactionResponse;
import com.brendalcf.meu_bolso.entity.Transaction;
import com.brendalcf.meu_bolso.entity.Transaction.*;
import com.brendalcf.meu_bolso.repository.CardRepository;
import com.brendalcf.meu_bolso.repository.CategoryRepository;
import com.brendalcf.meu_bolso.repository.TransactionRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository repository;
    private final CategoryRepository categoryRepository;
    private final CardRepository cardRepository;

    public TransactionService(
            TransactionRepository repository,
            CategoryRepository categoryRepository,
            CardRepository cardRepository) {

        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.cardRepository = cardRepository;
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> findAll(
            Long userId,
            String month) {

        List<Transaction> transactions;

        if (month == null) {
            transactions =
                repository.findAllByUserIdOrderByTransactionDateDescIdDesc(
                    userId);
        } else {
            YearMonth reference;

            try {
                reference = YearMonth.parse(month);
            } catch (DateTimeParseException exception) {
                throw badRequest("Invalid month. Use YYYY-MM");
            }

            transactions = repository
                .findAllByUserIdAndTransactionDateGreaterThanEqualAndTransactionDateLessThanOrderByTransactionDateDescIdDesc(
                    userId,
                    reference.atDay(1),
                    reference.plusMonths(1).atDay(1)
                );
        }

        return transactions.stream()
                .map(this::toResponse)
                .toList();
    }

    public TransactionResponse create(
            Long userId,
            TransactionRequest request) {

        return save(new Transaction(userId), userId, request);
    }

    public TransactionResponse update(
            Long userId,
            Long id,
            TransactionRequest request) {

        return save(findTransaction(userId, id), userId, request);
    }

    public void delete(Long userId, Long id) {
        repository.delete(findTransaction(userId, id));
    }

    private TransactionResponse save(
            Transaction transaction,
            Long userId,
            TransactionRequest request) {

        validate(userId, request);

        transaction.update(
                request.categoryId(),
                request.cardId(),
                request.description().strip(),
                request.amount(),
                request.type(),
                request.paymentMethod(),
                request.transactionDate(),
                request.dueDate(),
                request.status()
        );

        try {
            return toResponse(repository.saveAndFlush(transaction));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unable to save transaction"
            );
        }
    }

    private void validate(
            Long userId,
            TransactionRequest request) {

        if (request.type() == Type.EXPENSE &&
                (request.categoryId() == null ||
                 request.paymentMethod() == null)) {

            throw badRequest(
                    "Expense requires category and payment method");
        }

        if (request.categoryId() != null &&
                categoryRepository.findByIdAndUserId(
                        request.categoryId(), userId).isEmpty()) {

            throw badRequest("Invalid category");
        }

        if (request.paymentMethod() == PaymentMethod.CREDIT) {
            if (request.type() != Type.EXPENSE ||
                    request.cardId() == null ||
                    !cardRepository.existsByIdAndUserId(
                            request.cardId(), userId)) {

                throw badRequest("Invalid credit card");
            }

        } else if (request.cardId() != null) {
            throw badRequest(
                    "Card is only allowed for credit purchases");
        }

        if (request.status() == Status.PENDING &&
                request.dueDate() == null) {

            throw badRequest(
                    "Pending transaction requires a due date");
        }
    }

    private Transaction findTransaction(Long userId, Long id) {
        return repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Transaction not found"
                ));
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST, message);
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getCategoryId(),
                transaction.getCardId(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getPaymentMethod(),
                transaction.getTransactionDate(),
                transaction.getDueDate(),
                transaction.getStatus()
        );
    }
}
