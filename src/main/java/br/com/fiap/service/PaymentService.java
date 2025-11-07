package br.com.fiap.service;

import br.com.fiap.config.RabbitConfig;
import br.com.fiap.dto.PaymentMessage;
import br.com.fiap.dto.PaymentRequest;
import br.com.fiap.dto.PaymentResponse;
import br.com.fiap.entity.PaymentTransaction;
import br.com.fiap.repository.PaymentTransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentTransactionRepository repository;
    private final RabbitTemplate rabbitTemplate;

    public PaymentService(PaymentTransactionRepository repository, RabbitTemplate rabbitTemplate) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Transactional
    public String createPayment(PaymentRequest request) {
        String txId = UUID.randomUUID().toString();

        PaymentTransaction tx = new PaymentTransaction();
        tx.setTransactionId(txId);
        tx.setAmount(request.getAmount());
        tx.setEmail(request.getEmail());
        tx.setStatus("PENDING");
        tx.setCreatedAt(OffsetDateTime.now());
        repository.save(tx);

        // Envia mensagem para fila de processamento
        PaymentMessage message = new PaymentMessage(txId, request);
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.REQUEST_ROUTING_KEY, message);
            log.info("Mensagem de pagamento enviada para a fila (txId={})", txId);
        } catch (Exception ex) {
            // Em caso de falha de mensageria, registrar e manter a transação pendente
            log.error("Falha ao enviar mensagem para RabbitMQ (txId={}): {}", txId, ex.getMessage());
        }

        return txId;
    }

    @Transactional
    public void handleResponse(PaymentResponse response) {
        repository.findByTransactionId(response.getTransactionId()).ifPresent(tx -> {
            tx.setStatus(response.getStatus());
            tx.setUpdatedAt(OffsetDateTime.now());
            repository.save(tx);
            log.info("Transacao atualizada (txId={} status={})", response.getTransactionId(), response.getStatus());
        });
    }
}
