package com.mymoney.common.exception;

import lombok.Getter;

@Getter
public class MyMoneyException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String errorCode;

    public MyMoneyException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public MyMoneyException(MyMoneyErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode.getCode();
    }
}
