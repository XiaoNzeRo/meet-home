package com.jxufe.nzy.lease.web.app.service.impl;

import com.jxufe.nzy.lease.web.app.service.SmsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SmsServiceImplTest {

    private SmsService service;

    @Autowired
    public void setService(SmsService service) {
        this.service = service;
    }

    @Test
    void sendCode() {
        // service.sendCode("00000000000", "1234");
    }
}