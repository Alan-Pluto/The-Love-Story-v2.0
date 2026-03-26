package com.lovestory.service;

import com.lovestory.mail.MailSendRequest;

public interface MailSenderService {

    void sendPlain(MailSendRequest request);
}
