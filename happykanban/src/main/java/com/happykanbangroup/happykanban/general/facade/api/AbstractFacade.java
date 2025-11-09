package com.happykanbangroup.happykanban.general.facade.api;

import com.happykanbangroup.happykanban.general.facade.api.exception.ExceptionDto;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;


public abstract class AbstractFacade {

    protected final SimpMessagingTemplate simpMessagingTemplate;

    protected AbstractFacade(SimpMessagingTemplate messaging) {
        this.simpMessagingTemplate = messaging;
    }
    @MessageExceptionHandler
    @SendToUser("/queue/error")
    public ExceptionDto handleException(Exception ex) {
        ex.printStackTrace();
        return new ExceptionDto(ex.getClass().getName(), ex.getMessage());
    }

}
