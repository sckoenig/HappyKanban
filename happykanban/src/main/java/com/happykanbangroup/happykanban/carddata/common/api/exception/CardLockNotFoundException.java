package com.happykanbangroup.happykanban.carddata.common.api.exception;

public class CardLockNotFoundException extends Exception{

    public static final String NOT_FOUND_EXCEPTION_MESSAGE = "There is no lock for this card";

    public CardLockNotFoundException(){
        super(NOT_FOUND_EXCEPTION_MESSAGE);
    }
}
