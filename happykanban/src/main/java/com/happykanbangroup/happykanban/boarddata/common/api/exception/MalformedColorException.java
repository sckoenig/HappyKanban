package com.happykanbangroup.happykanban.boarddata.common.api.exception;

public class MalformedColorException extends Exception {

    public static final String EXCEPTION_MESSAGE = "Color must be in hex color code.";

    public MalformedColorException(){
        super(EXCEPTION_MESSAGE);
    }

}
