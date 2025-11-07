package br.com.fiap.controller;

import br.com.fiap.dto.PaymentRequest;
import br.com.fiap.repository.PaymentTransactionRepository;
import br.com.fiap.service.PaymentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger log = LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService;
    private final PaymentTransactionRepository repository;

    public PaymentController(PaymentService paymentService, PaymentTransactionRepository repository) {
        this.paymentService = paymentService;
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> createPayment(@Valid @RequestBody PaymentRequest request) {
        log.info("Recebendo pedido de pagamento para {}", request.getEmail());
        String txId = paymentService.createPayment(request);
        return ResponseEntity.ok(Map.of("transactionId", txId));
    }

    @GetMapping("/{transactionId}")
    public ResponseEntity<?> getStatus(@PathVariable String transactionId) {
        return repository.findByTransactionId(transactionId)
                .map(tx -> ResponseEntity.ok(Map.of(
                        "transactionId", tx.getTransactionId(),
                        "status", tx.getStatus(),
                        "amount", tx.getAmount().toString(),
                        "email", tx.getEmail()
                )))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
