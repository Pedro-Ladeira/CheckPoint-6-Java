package br.com.fiap.service;

import br.com.fiap.config.RabbitConfig;
import br.com.fiap.dto.PaymentRequest;
import br.com.fiap.dto.PaymentMessage;
import br.com.fiap.entity.PaymentTransaction;
import br.com.fiap.repository.PaymentTransactionRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class PaymentServiceUnitTest {

    @Mock
    private PaymentTransactionRepository repository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private PaymentService paymentService;

    @Captor
    private ArgumentCaptor<PaymentTransaction> txCaptor;

    private AutoCloseable mocks;

    @BeforeEach
    void setup() {
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardown() throws Exception {
        if (mocks != null) mocks.close();
    }

    @Test
    void createPayment_shouldPersistAndSendMessage() {
        PaymentRequest req = new PaymentRequest();
        req.setAmount(BigDecimal.valueOf(100.50));
        req.setCardHolder("Teste");
        req.setCardNumber("4111111111111111");
        req.setExpiry("12/2026");
        req.setCvv("123");
        req.setEmail("teste@example.com");

        when(repository.save(any(PaymentTransaction.class))).thenAnswer(inv -> inv.getArgument(0));

        String txId = paymentService.createPayment(req);

        assertNotNull(txId);
        verify(repository, times(1)).save(txCaptor.capture());
        PaymentTransaction saved = txCaptor.getValue();
        assertEquals(req.getEmail(), saved.getEmail());

        // specify the message type to avoid ambiguous overloaded method
        verify(rabbitTemplate, times(1)).convertAndSend(eq(RabbitConfig.EXCHANGE), eq(RabbitConfig.REQUEST_ROUTING_KEY), any(PaymentMessage.class));
    }

    @Test
    void handleResponse_shouldUpdateStatus() {
        PaymentTransaction tx = new PaymentTransaction();
        tx.setTransactionId("tx-1");
        tx.setStatus("PENDING");

        when(repository.findByTransactionId("tx-1")).thenReturn(Optional.of(tx));

        paymentService.handleResponse(new br.com.fiap.dto.PaymentResponse("tx-1", "CONFIRMED", "ok"));

        verify(repository, times(1)).save(any(PaymentTransaction.class));
        assertEquals("CONFIRMED", tx.getStatus());
    }
}
