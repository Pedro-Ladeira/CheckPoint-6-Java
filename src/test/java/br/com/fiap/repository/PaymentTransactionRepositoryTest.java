package br.com.fiap.repository;

import br.com.fiap.entity.PaymentTransaction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PaymentTransactionRepositoryTest {

    @Autowired
    private PaymentTransactionRepository repository;

    @Test
    void saveAndFindByTransactionId() {
        PaymentTransaction tx = new PaymentTransaction();
        tx.setTransactionId("tx-123");
        tx.setAmount(BigDecimal.valueOf(50.0));
        tx.setEmail("teste@ex.com");
        tx.setStatus("PENDING");
        tx.setCreatedAt(OffsetDateTime.now());

        repository.save(tx);

        var found = repository.findByTransactionId("tx-123");
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("teste@ex.com");
    }
}
