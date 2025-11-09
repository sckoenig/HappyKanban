package com.happykanbangroup.happykanban.boarddata.common.api.exception;

public class ColumnLockCouldNotBeAcquiredException extends Exception {

    public ColumnLockCouldNotBeAcquiredException(String message){
        super(message);
    }
}
