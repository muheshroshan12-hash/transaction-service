package com.banking.transaction.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class AccountNumberAlreadyUsedException extends RuntimeException {

    public AccountNumberAlreadyUsedException(String accountNumber) {
        super("Account number is already registered: " + accountNumber);
    }
}
