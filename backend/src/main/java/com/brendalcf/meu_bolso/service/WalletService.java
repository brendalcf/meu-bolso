package com.brendalcf.meu_bolso.service;

import com.brendalcf.meu_bolso.dto.WalletDtos.*;
import com.brendalcf.meu_bolso.entity.Card;
import com.brendalcf.meu_bolso.entity.Transaction;
import com.brendalcf.meu_bolso.repository.CardRepository;
import com.brendalcf.meu_bolso.repository.TransactionRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@Transactional
public class WalletService {

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;

    public WalletService(
            CardRepository cardRepository,
            TransactionRepository transactionRepository) {
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public List<CardResponse> findAll(Long userId, LocalDate referenceDate) {
        LocalDate date = resolveDate(referenceDate);

        return cardRepository.findAllByUserIdOrderByIdAsc(userId)
                .stream()
                .map(card -> toResponse(userId, card, date))
                .toList();
    }

    public CardResponse create(Long userId, CardRequest request) {
        return save(new Card(userId), userId, request);
    }

    public CardResponse update(Long userId, Long id, CardRequest request) {
        return save(findCard(userId, id), userId, request);
    }

    public void delete(Long userId, Long id) {
        Card card = findCard(userId, id);

        try {
            cardRepository.delete(card);
            cardRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Card is in use");
        }
    }

    @Transactional(readOnly = true)
    public List<ReminderResponse> reminders(
            Long userId, LocalDate referenceDate) {

        LocalDate date = resolveDate(referenceDate);
        LocalDate end = date.plusDays(31);

        List<ReminderResponse> reminders = new ArrayList<>();

        transactionRepository
            .findAllByUserIdAndStatusAndTypeOrderByDueDateAsc(
                userId,
                Transaction.Status.PENDING,
                Transaction.Type.EXPENSE)
            .stream()
            .filter(t -> t.getDueDate() != null &&
                    !t.getDueDate().isAfter(end))
            .forEach(t -> reminders.add(new ReminderResponse(
                    "BILL",
                    t.getDescription(),
                    t.getDueDate(),
                    t.getAmount(),
                    ChronoUnit.DAYS.between(date, t.getDueDate()),
                    t.getId(),
                    t.getCardId()
            )));

        for (CardResponse card : findAll(userId, date)) {

            if (!card.closingDate().isAfter(end)) {
                reminders.add(new ReminderResponse(
                    "CARD_CLOSING",
                    card.name() + " - invoice closing",
                    card.closingDate(),
                    card.currentInvoice(),
                    ChronoUnit.DAYS.between(date, card.closingDate()),
                    null,
                    card.id()));
            }

            if (!card.dueDate().isAfter(end)) {
                reminders.add(new ReminderResponse(
                    "CARD_DUE",
                    card.name() + " - invoice due date",
                    card.dueDate(),
                    card.currentInvoice(),
                    ChronoUnit.DAYS.between(date, card.dueDate()),
                    null,
                    card.id()));
            }
        }

        return reminders.stream()
                .sorted(Comparator.comparing(ReminderResponse::date))
                .toList();
    }

    private CardResponse save(
            Card card, Long userId, CardRequest request) {

        card.update(
            request.name().strip(),
            request.lastFour(),
            request.closingDay(),
            request.dueDay());

        return toResponse(
            userId,
            cardRepository.saveAndFlush(card),
            resolveDate(null));
    }

    private Card findCard(Long userId, Long id) {
        return cardRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Card not found"));
    }

    private CardResponse toResponse(
            Long userId, Card card, LocalDate reference) {

        YearMonth month = YearMonth.from(reference);

        LocalDate closing = dayInMonth(month, card.getClosingDay());

        if (closing.isBefore(reference)) {
            closing = dayInMonth(
                    month.plusMonths(1), card.getClosingDay());
        }

        YearMonth closingMonth = YearMonth.from(closing);

        LocalDate start = dayInMonth(
                closingMonth.minusMonths(1),
                card.getClosingDay()).plusDays(1);

        LocalDate due = dayInMonth(closingMonth, card.getDueDay());

        if (!due.isAfter(closing)) {
            due = dayInMonth(
                    closingMonth.plusMonths(1), card.getDueDay());
        }

        BigDecimal invoice = transactionRepository
            .findAllByUserIdAndCardIdAndStatusAndTransactionDateGreaterThanEqualAndTransactionDateLessThanEqual(
                userId,
                card.getId(),
                Transaction.Status.CONFIRMED,
                start,
                reference)
            .stream()
            .map(Transaction::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CardResponse(
                card.getId(), card.getName(), card.getLastFour(),
                card.getClosingDay(), card.getDueDay(),
                start, closing, due, invoice);
    }

    private LocalDate dayInMonth(YearMonth month, int day) {
        return month.atDay(Math.min(day, month.lengthOfMonth()));
    }

    private LocalDate resolveDate(LocalDate date) {
        return date == null
                ? LocalDate.now(ZoneId.of("America/Sao_Paulo"))
                : date;
    }
}
