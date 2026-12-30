package com.ruoyi.erp.common.exception;

public class InsufficientBalanceException extends RuntimeException{
    private String message;

    public String getMessage() {
        return message;
    }
    public InsufficientBalanceException(String message) {
        this.message = message;
    }
}
