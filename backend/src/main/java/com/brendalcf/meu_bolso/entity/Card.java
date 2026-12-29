package com.brendalcf.meu_bolso.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String name;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "last_four", nullable = false,
        length = 4, columnDefinition = "char(4)")
    private String lastFour;

    @Column(name = "closing_day", nullable = false)
    private short closingDay;

    @Column(name = "due_day", nullable = false)
    private short dueDay;

    protected Card() {
    }

    public Card(Long userId) {
        this.userId = userId;
    }

    public void update(
            String name,
            String lastFour,
            short closingDay,
            short dueDay) {

        this.name = name;
        this.lastFour = lastFour;
        this.closingDay = closingDay;
        this.dueDay = dueDay;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getLastFour() { return lastFour; }
    public short getClosingDay() { return closingDay; }
    public short getDueDay() { return dueDay; }
}
