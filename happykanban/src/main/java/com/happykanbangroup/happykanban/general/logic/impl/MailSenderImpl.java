package com.happykanbangroup.happykanban.general.logic.impl;

import com.happykanbangroup.happykanban.general.logic.api.MailSender;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;

@Service
@Profile("live")
public class MailSenderImpl implements MailSender {

    private final JavaMailSender sender;

    @Value("${spring.mail.username}")
    private String fromAddress;

    @Autowired
    public MailSenderImpl(JavaMailSender sender) {
        this.sender = sender;
    }

    @Override
    public void send(String receiver, String subject, String message, boolean asHTML) throws MessagingException {
        MimeMessage mimeMessage = sender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");
        helper.setFrom(fromAddress);
        helper.setTo(receiver);
        helper.setSubject(subject);
        helper.setText(message, asHTML);
        sender.send(mimeMessage);
    }
}
