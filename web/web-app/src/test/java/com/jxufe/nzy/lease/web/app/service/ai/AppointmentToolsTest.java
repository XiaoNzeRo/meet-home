package com.jxufe.nzy.lease.web.app.service.ai;

import com.jxufe.nzy.lease.web.app.service.ai.tool.AppointmentTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@Slf4j
@SpringBootTest
class AppointmentToolsTest {

    @Autowired
    private AppointmentTools appointmentTools;

//    @Test
    void createViewAppointment() {
        log.info(appointmentTools.createViewAppointment(1L,
                22L,
                "2026-02-03 12:00",
                "测试用户",
                "00000000000",
                ""));
    }
}