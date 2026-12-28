package com.helpdesk.web;

import com.helpdesk.config.EscalationScheduler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.annotation.Scheduled;

import static org.junit.jupiter.api.Assertions.*;

/** KAN-34 / CR-01: the automatic escalation check is wired into the application and scheduled. */
@SpringBootTest(properties = "helpdesk.demo-data=false")
class EscalationSchedulerConfigTest {

    @Autowired private EscalationScheduler scheduler;

    @Test
    void escalationCheckIsScheduledAndRunsWithoutOverdueTickets_CR01() throws Exception {
        Scheduled scheduled = EscalationScheduler.class.getMethod("runEscalationCheck").getAnnotation(Scheduled.class);
        assertNotNull(scheduled, "runEscalationCheck must be scheduled");
        assertEquals("${helpdesk.escalation.interval:PT5M}", scheduled.fixedDelayString());

        assertTrue(scheduler.runEscalationCheck().isEmpty());
    }
}
