package com.happykanbangroup.happykanban.general.logic.impl;

import com.happykanbangroup.happykanban.general.logic.api.MailSender;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile({"local", "test"})
public class DummyMailSenderImpl implements MailSender {

    @Override
    public void send(String receiver, String subject, String message, boolean asHTML) {
        // just log instead of sending
        System.out.printf("FAKE EMAIL: to=%s subject=%s message=%s%n", receiver, subject, message);
    }

}
