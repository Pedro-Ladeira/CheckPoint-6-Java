package br.com.fiap.listener;

import br.com.fiap.config.RabbitConfig;
import br.com.fiap.dto.PaymentResponse;
import br.com.fiap.entity.PaymentTransaction;
import br.com.fiap.repository.PaymentTransactionRepository;
import br.com.fiap.service.EmailService;
import br.com.fiap.service.PaymentService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentResponseListener {

    private final PaymentService paymentService;
    private final PaymentTransactionRepository repository;
    private final EmailService emailService;

    public PaymentResponseListener(PaymentService paymentService, PaymentTransactionRepository repository, EmailService emailService) {
        this.paymentService = paymentService;
        this.repository = repository;
        this.emailService = emailService;
    }

    @RabbitListener(queues = RabbitConfig.RESPONSE_QUEUE)
    public void onResponse(PaymentResponse response) {
        // Atualiza status no banco
        paymentService.handleResponse(response);

        if ("CONFIRMED".equalsIgnoreCase(response.getStatus())) {
            repository.findByTransactionId(response.getTransactionId()).ifPresent(tx -> {
                // Envia e-mail de confirmação
                emailService.sendPaymentConfirmation(tx.getEmail(), response.getTransactionId(), tx.getAmount().toString());
            });
        }
    }
}

