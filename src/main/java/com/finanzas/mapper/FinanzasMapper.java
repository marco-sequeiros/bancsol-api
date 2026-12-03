package com.finanzas.mapper;

import com.finanzas.dto.request.CreateTransactionRequest;
import com.finanzas.dto.request.CreateUserRequest;
import com.finanzas.dto.response.TransactionResponse;
import com.finanzas.dto.response.UserResponse;
import com.finanzas.entity.Transaction;
import com.finanzas.entity.User;
import com.finanzas.enums.Currency;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class FinanzasMapper {
    public User toEntity(CreateUserRequest request, LocalDate createDate) {
        return User.create(request.getName().trim(), createDate);
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getCreateDate());
    }

    public Transaction toEntity(User user, CreateTransactionRequest request, Currency currency) {
        return new Transaction(user, request.getAmount(), request.getDescription().trim(), request.getDateTransaction(),
                request.getSource().trim(), currency);
    }

    public TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(transaction.getId(), transaction.getUser().getId(), transaction.getAmount(),
                transaction.getDescription(), transaction.getDateTransaction(), transaction.getSource(), transaction.getCurrency());
    }
}
