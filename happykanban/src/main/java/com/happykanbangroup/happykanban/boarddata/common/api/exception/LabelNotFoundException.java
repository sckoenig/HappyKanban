package com.happykanbangroup.happykanban.boarddata.common.api.exception;

public class LabelNotFoundException extends Exception{

    public static final String NOT_FOUND_EXCEPTION_MESSAGE = "There is no such Label for this board";

        public LabelNotFoundException(){
            super(NOT_FOUND_EXCEPTION_MESSAGE);
        }
}
