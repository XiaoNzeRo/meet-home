package com.jxufe.nzy.lease.web.admin.schedule;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ScheduleTasksTest {

    private ScheduleTasks scheduleTasks;

    @Autowired
    public void setScheduleTasks(ScheduleTasks scheduleTasks) {
        this.scheduleTasks = scheduleTasks;
    }

    @Test
    public void checkLeaseStatus() {
        scheduleTasks.checkLeaseStatus();
    }

    @Test
    public void checkViewAppointmentExpired() {
        scheduleTasks.checkViewAppointmentExpired();
    }

    @Test
    public void checkLeaseLegal() {
        scheduleTasks.checkLeaseLegal();
    }

}