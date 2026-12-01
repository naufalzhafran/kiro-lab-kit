package com.labbank.payment.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.labbank.payment.domain.Bill;
import com.labbank.payment.domain.BillStatus;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;

// Task 2
@JdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(BillRepository.class)
class BillRepositoryTest {

    @Autowired
    BillRepository bills;

    @Test
    void findByNumber_returnsSampleBill() {
        Bill bill = bills.findByNumber("512345678901").orElseThrow();

        assertThat(bill.biller()).isEqualTo("PLN");
        assertThat(bill.amount()).isEqualByComparingTo(new BigDecimal("350000.00"));
        assertThat(bill.status()).isEqualTo(BillStatus.UNPAID);
    }
}
