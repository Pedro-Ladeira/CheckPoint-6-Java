package br.com.fiap.listener;

import br.com.fiap.config.RabbitConfig;
import br.com.fiap.dto.PaymentMessage;
import br.com.fiap.dto.PaymentResponse;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class PaymentRequestListener {

    private final RabbitTemplate rabbitTemplate;
    private final Random random = new Random();

    public PaymentRequestListener(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = RabbitConfig.REQUEST_QUEUE)
    public void onRequest(PaymentMessage message) {
        // Simula processamento e integração com o Banco Tranquilo (sem delay para testes)

        String txId = message.getTransactionId();

        // Aprova aleatoriamente (80% chance de aprovar)
        boolean approved = random.nextInt(100) < 80;

        PaymentResponse response = new PaymentResponse();
        response.setTransactionId(txId);
        if (approved) {
            response.setStatus("CONFIRMED");
            response.setMessage("Pagamento confirmado pelo Banco Tranquilo");
        } else {
            response.setStatus("DECLINED");
            response.setMessage("Pagamento recusado pelo Banco Tranquilo");
        }

        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.RESPONSE_ROUTING_KEY, response);
    }
}
