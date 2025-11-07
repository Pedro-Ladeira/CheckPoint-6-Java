package br.com.fiap.listener;

import br.com.fiap.config.RabbitConfig;
import br.com.fiap.dto.PaymentMessage;
import br.com.fiap.dto.PaymentRequest;
import br.com.fiap.dto.PaymentResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

class PaymentRequestListenerTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    private PaymentRequestListener listener;

    @Captor
    private ArgumentCaptor<PaymentResponse> responseCaptor;

    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        listener = new PaymentRequestListener(rabbitTemplate);
        responseCaptor = ArgumentCaptor.forClass(PaymentResponse.class);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (mocks != null) mocks.close();
    }

    @Test
    void onRequest_shouldSendResponseWithSameTransactionId() {
        PaymentRequest req = new PaymentRequest();
        req.setAmount(java.math.BigDecimal.TEN);
        req.setCardHolder("Teste");
        req.setCardNumber("4111111111111111");
        req.setExpiry("12/2026");
        req.setCvv("123");
        req.setEmail("teste@example.com");

        PaymentMessage message = new PaymentMessage("tx-xyz", req);

        listener.onRequest(message);

        verify(rabbitTemplate).convertAndSend(org.mockito.ArgumentMatchers.eq(RabbitConfig.EXCHANGE), org.mockito.ArgumentMatchers.eq(RabbitConfig.RESPONSE_ROUTING_KEY), responseCaptor.capture());
        PaymentResponse resp = responseCaptor.getValue();
        assertThat(resp).isNotNull();
        assertThat(resp.getTransactionId()).isEqualTo("tx-xyz");
        assertThat(resp.getStatus()).isIn("CONFIRMED", "DECLINED");
    }
}
