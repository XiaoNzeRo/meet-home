package com.jxufe.nzy.lease.common.email;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class EmailHandlerTest {

    private EmailHandler emailHandler;

    @Autowired
    public void setEmailHandler(EmailHandler emailHandler) {
        this.emailHandler = emailHandler;
    }

    @Test
    public void testGeneralSender() {
//        emailHandler.sendGeneralEmail("测试", "test", "user@example.com");
    }

}
