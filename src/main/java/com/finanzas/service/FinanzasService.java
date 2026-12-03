package com.finanzas.service;

import com.finanzas.dto.request.CreateTransactionRequest;
import com.finanzas.dto.request.CreateUserRequest;
import com.finanzas.dto.response.*;
import com.finanzas.entity.Transaction;
import com.finanzas.entity.User;
import com.finanzas.enums.Currency;
import com.finanzas.mapper.FinanzasMapper;
import com.finanzas.repository.TransactionRepository;
import com.finanzas.repository.UserRepository;
import com.finanzas.service.external.HexaRateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FinanzasService {
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final HexaRateService hexaRateService;
    private final FinanzasMapper mapper;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        return mapper.toResponse(userRepository.save(mapper.toEntity(request, LocalDate.now())));
    }

    @Transactional
    public TransactionResponse createTransaction(Long userId, CreateTransactionRequest request) {
        Currency currency = parseCurrency(request.getCurrency());
        User user = requireUser(userId);
        return mapper.toResponse(transactionRepository.save(mapper.toEntity(user, request, currency)));
    }

    public List<TransactionResponse> getTransactions(Long userId) {
        requireUser(userId);
        return transactionRepository.findAllByUserIdOrderByDateTransactionDescIdDesc(userId).stream()
                .map(mapper::toResponse).toList();
    }

    public TransactionResponse getTransaction(Long userId, Long transactionId) {
        requireUser(userId);
        Transaction transaction = transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transacción no encontrada"));
        return mapper.toResponse(transaction);
    }

    public ExchangeRateResponse getExchangeRate() {
        return hexaRateService.getUsdBobRate();
    }

    public BalanceResponse getBalance(Long userId, LocalDate startDate, LocalDate endDate, String currencyCode) {
        Currency currency = parseCurrency(currencyCode);

        if (startDate == null || endDate == null || startDate.isAfter(endDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rango de fechas es inválido");
        }

        requireUser(userId);
        List<Transaction> transactions = transactionRepository.findAllByUserIdAndDateTransactionBetween(userId, startDate, endDate);

        BigDecimal requestedCurrencyTotal  = BigDecimal.ZERO;
        BigDecimal currencyToConvertTotal = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            if (transaction.getCurrency() == currency) {
                requestedCurrencyTotal = requestedCurrencyTotal.add(transaction.getAmount());
            } else {
                currencyToConvertTotal = currencyToConvertTotal.add(transaction.getAmount());
            }
        }

        ExchangeRateResponse rate = null;
        if (currencyToConvertTotal.signum() != 0) {
            rate = getExchangeRate();
            BigDecimal converted = currency == Currency.BOB
                    ? currencyToConvertTotal.multiply(rate.getRate())
                    : currencyToConvertTotal.divide(rate.getRate(), MathContext.DECIMAL128);
            requestedCurrencyTotal = requestedCurrencyTotal.add(converted);
        }
        return new BalanceResponse(userId, startDate, endDate, currency,
                requestedCurrencyTotal.setScale(2, RoundingMode.HALF_UP), transactions.size(), rate);
    }

    private User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private Currency parseCurrency(String value) {
        try {
            return Currency.valueOf(value == null ? "" : value);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Moneda no soportada: solo BOB o USD");
        }
    }
}
