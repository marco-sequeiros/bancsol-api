package com.finanzas.entity;

import com.finanzas.enums.Currency;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transaction")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(name = "date_transaction", nullable = false)
    private LocalDate dateTransaction;

    @Column(nullable = false, length = 150)
    private String source;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private Currency currency;

    public Transaction(User user, BigDecimal amount, String description, LocalDate dateTransaction,
                  String source, Currency currency) {
        this.user = user;
        this.amount = amount;
        this.description = description;
        this.dateTransaction = dateTransaction;
        this.source = source;
        this.currency = currency;
    }
}
