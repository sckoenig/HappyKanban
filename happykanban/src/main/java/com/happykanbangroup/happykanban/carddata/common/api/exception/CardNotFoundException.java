package com.happykanbangroup.happykanban.carddata.common.api.exception;

public class CardNotFoundException extends Exception{

    public static final String NOT_FOUND_EXCEPTION_MESSAGE = "Card couldn't be found";

    public CardNotFoundException(){
        super(NOT_FOUND_EXCEPTION_MESSAGE);
    }
}
