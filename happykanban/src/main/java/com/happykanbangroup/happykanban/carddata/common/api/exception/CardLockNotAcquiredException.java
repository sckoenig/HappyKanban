package com.happykanbangroup.happykanban.carddata.common.api.exception;

public class CardLockNotAcquiredException extends Exception {
    public static final String NOT_ACQUIRED_EXCEPTION_MESSAGE = "User does not own lock";

    public CardLockNotAcquiredException(){
        super(NOT_ACQUIRED_EXCEPTION_MESSAGE);
    }
}
