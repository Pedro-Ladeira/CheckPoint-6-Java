package br.com.fiap.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPaymentConfirmation(String to, String transactionId, String amount) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(to);
            msg.setSubject("Confirmação de pagamento - Banco Tranquilo");
            msg.setText(String.format("Seu pagamento (transação %s) no valor de %s foi confirmado. Obrigado.", transactionId, amount));
            mailSender.send(msg);
            log.info("E-mail de confirmação enviado para {} (txId={})", to, transactionId);
        } catch (Exception ex) {
            log.error("Falha ao enviar e-mail para {} (txId={}): {}", to, transactionId, ex.getMessage());
        }
    }
}
