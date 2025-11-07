package br.com.fiap.listener;

import br.com.fiap.dto.PaymentResponse;
import br.com.fiap.entity.PaymentTransaction;
import br.com.fiap.repository.PaymentTransactionRepository;
import br.com.fiap.service.EmailService;
import br.com.fiap.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PaymentResponseListenerTest {

    @Mock
    private PaymentService paymentService;

    @Mock
    private PaymentTransactionRepository repository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private PaymentResponseListener listener;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void onResponse_confirmedShouldUpdateAndSendEmail() {
        PaymentTransaction tx = new PaymentTransaction();
        tx.setTransactionId("tx-1");
        tx.setEmail("teste@ex.com");
        tx.setAmount(BigDecimal.valueOf(10.0));
        tx.setStatus("PENDING");
        tx.setCreatedAt(OffsetDateTime.now());

        when(repository.findByTransactionId("tx-1")).thenReturn(Optional.of(tx));

        PaymentResponse resp = new PaymentResponse();
        resp.setTransactionId("tx-1");
        resp.setStatus("CONFIRMED");
        resp.setMessage("ok");

        listener.onResponse(resp);

        verify(paymentService, times(1)).handleResponse(resp);
        verify(repository, times(1)).findByTransactionId("tx-1");
        verify(emailService, times(1)).sendPaymentConfirmation(eq("teste@ex.com"), eq("tx-1"), anyString());
    }
}
