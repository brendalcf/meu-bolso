package com.brendalcf.meu_bolso.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
public class Transaction {

    public enum Type {
        INCOME, EXPENSE
    }

    public enum PaymentMethod {
        PIX, CASH, DEBIT, CREDIT
    }

    public enum Status {
        PENDING, CONFIRMED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "card_id")
    private Long cardId;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Type type;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", length = 20)
    private PaymentMethod paymentMethod;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    protected Transaction() {
    }

    public Transaction(Long userId) {
        this.userId = userId;
    }

    public void update(
            Long categoryId,
            Long cardId,
            String description,
            BigDecimal amount,
            Type type,
            PaymentMethod paymentMethod,
            LocalDate transactionDate,
            LocalDate dueDate,
            Status status) {

        this.categoryId = categoryId;
        this.cardId = cardId;
        this.description = description;
        this.amount = amount;
        this.type = type;
        this.paymentMethod = paymentMethod;
        this.transactionDate = transactionDate;
        this.dueDate = dueDate;
        this.status = status;
    }

    public Long getId() { return id; }
    public Long getCategoryId() { return categoryId; }
    public Long getCardId() { return cardId; }
    public String getDescription() { return description; }
    public BigDecimal getAmount() { return amount; }
    public Type getType() { return type; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public LocalDate getTransactionDate() { return transactionDate; }
    public LocalDate getDueDate() { return dueDate; }
    public Status getStatus() { return status; }
}
