package com.happykanbangroup.happykanban.general.logic.api;

import javax.mail.MessagingException;

public interface MailSender {
    /**
     * Send a mail to the specified address
     * @param receiver the email address of the receiver
     * @param subject the subject of the mail
     * @param message the message to send
     * @param asHTML if the message should be sent as HTML
     */
    void send(String receiver, String subject, String message, boolean asHTML) throws MessagingException;
}