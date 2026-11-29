package com.jxufe.nzy.lease.web.app.schedule;

import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RentBillScheduleTest {

    @Autowired
    private RentBillSchedule rentBillSchedule;

    @Test
    public void testGenerateRentBills() {
        rentBillSchedule.generateRentBills();
    }

}