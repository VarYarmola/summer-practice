package dev.vorstu.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailUtil {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailUtil(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendConfirmationEmail(String to, String fio, String confirmationLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject("Подтверждение регистрации");
        message.setText(
                "Здравствуйте, " + fio + "!\n\n" +
                        "Для завершения регистрации перейдите по ссылке:\n" +
                        confirmationLink + "\n\n" +
                        "Ссылка действительна 24 часа.\n\n" +
                        "Если вы не регистрировались, проигнорируйте это письмо."
        );
        mailSender.send(message);
    }

    public void sendConfirmationEmailWithPassword(String to, String fio, String confirmationLink, String temporaryPassword) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject("Подтверждение регистрации");
        message.setText(
                "Здравствуйте, " + fio + "!\n\n" +
                        "Для завершения регистрации перейдите по ссылке:\n" +
                        confirmationLink + "\n\n" +
                        "Ваш временный пароль для входа: " + temporaryPassword + "\n\n" +
                        "⚠️ Рекомендуем сменить пароль после первого входа.\n\n" +
                        "Ссылка и пароль действительны 24 часа.\n\n" +
                        "Если вы не регистрировались, проигнорируйте это письмо."
        );
        mailSender.send(message);
    }
}