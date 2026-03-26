package com.lovestory.service.impl;

import com.lovestory.common.exception.BusinessException;
import com.lovestory.mail.MailSendRequest;
import com.lovestory.service.MailSenderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Properties;

@Service
public class MailSenderServiceImpl implements MailSenderService {

    private static final Logger log = LoggerFactory.getLogger(MailSenderServiceImpl.class);

    @Override
    public void sendPlain(MailSendRequest request) {
        validateRequest(request);
        String authUser = request.getSmtpUsername().trim();
        try {
            doSend(request, authUser);
        } catch (MailAuthenticationException ex) {
            log.error("smtp authentication failed: host={}, port={}, user={}, userHasAt={}, userLength={}, from={}, ssl={}, starttls={}, message={}",
                    request.getSmtpHost(),
                    request.getSmtpPort(),
                    maskEmail(authUser),
                    authUser.contains("@"),
                    authUser.length(),
                    maskEmail(request.getFrom()),
                    request.getSmtpSslEnable(),
                    request.getSmtpStarttlsEnable(),
                    ex.getMessage(),
                    ex);
            throw new BusinessException(5008, "SMTP用户名配置错误，请使用发件邮箱地址进行配置");
        } catch (Exception ex) {
            log.error("smtp send failed: host={}, port={}, user={}, userHasAt={}, userLength={}, from={}, ssl={}, starttls={}, errorClass={}, message={}",
                    request.getSmtpHost(),
                    request.getSmtpPort(),
                    maskEmail(authUser),
                    authUser.contains("@"),
                    authUser.length(),
                    maskEmail(request.getFrom()),
                    request.getSmtpSslEnable(),
                    request.getSmtpStarttlsEnable(),
                    ex.getClass().getName(),
                    ex.getMessage(),
                    ex);
            throw new BusinessException(5009, "SMTP发送失败，请检查服务器地址、端口和加密配置");
        }
    }

    private void doSend(MailSendRequest request, String authUsername) {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(request.getSmtpHost().trim());
        sender.setPort(request.getSmtpPort());
        sender.setUsername(authUsername);
        sender.setPassword(request.getSmtpPassword());

        Properties props = sender.getJavaMailProperties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.ssl.enable", String.valueOf(Boolean.TRUE.equals(request.getSmtpSslEnable())));
        props.put("mail.smtp.starttls.enable", String.valueOf(Boolean.TRUE.equals(request.getSmtpStarttlsEnable())));
        props.put("mail.smtp.starttls.required", String.valueOf(Boolean.TRUE.equals(request.getSmtpStarttlsEnable())));
        props.put("mail.smtp.ssl.trust", request.getSmtpHost().trim());
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.timeout", "10000");
        props.put("mail.smtp.connectiontimeout", "10000");
        props.put("mail.smtp.writetimeout", "10000");

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(request.getFrom().trim());
        message.setTo(request.getTo());
        message.setSubject(request.getSubject());
        message.setText(request.getText());
        sender.send(message);
    }

    private void validateRequest(MailSendRequest request) {
        if (request == null) {
            throw new BusinessException(5001, "邮件参数不能为空");
        }
        if (!StringUtils.hasText(request.getSmtpHost())
                || request.getSmtpPort() == null
                || !StringUtils.hasText(request.getSmtpUsername())
                || !StringUtils.hasText(request.getSmtpPassword())) {
            throw new BusinessException(5002, "SMTP配置不完整");
        }
        if (!StringUtils.hasText(request.getFrom())) {
            throw new BusinessException(5003, "发件人邮箱不能为空");
        }
        if (Boolean.TRUE.equals(request.getSmtpSslEnable()) && Boolean.TRUE.equals(request.getSmtpStarttlsEnable())) {
            throw new BusinessException(5007, "SSL与STARTTLS不能同时启用");
        }
        if (request.getTo() == null || request.getTo().length == 0) {
            throw new BusinessException(5004, "收件人不能为空");
        }
        if (!StringUtils.hasText(request.getSubject())) {
            throw new BusinessException(5005, "邮件主题不能为空");
        }
        if (!StringUtils.hasText(request.getText())) {
            throw new BusinessException(5006, "邮件内容不能为空");
        }
    }

    private String maskEmail(String email) {
        if (!StringUtils.hasText(email)) {
            return "";
        }
        String value = email.trim();
        int at = value.indexOf('@');
        if (at <= 1) {
            return "***";
        }
        return value.substring(0, 1) + "***" + value.substring(at - 1);
    }
}
