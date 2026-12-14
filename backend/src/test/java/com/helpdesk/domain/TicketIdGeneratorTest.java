package com.helpdesk.domain;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** KAN-5 AC4 / SR-05 / NFR-04: every ticket receives a unique identifier. */
class TicketIdGeneratorTest {

    @Test
    void firstIdentifiersFollowTheHdSixDigitFormatInIncreasingOrder_SR05() {
        TicketIdGenerator generator = new TicketIdGenerator();

        assertEquals("HD-000001", generator.next());
        assertEquals("HD-000002", generator.next());
        assertEquals("HD-000003", generator.next());
    }

    @Test
    void concurrentAllocationNeverReturnsTheSameIdentifierTwice_SR05_NFR04() throws InterruptedException {
        TicketIdGenerator generator = new TicketIdGenerator();
        Set<String> ids = ConcurrentHashMap.newKeySet();
        int threads = 10;
        int perThread = 100;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);

        for (int t = 0; t < threads; t++) {
            pool.submit(() -> {
                start.await();
                for (int i = 0; i < perThread; i++) {
                    ids.add(generator.next());
                }
                return null;
            });
        }
        start.countDown();
        pool.shutdown();
        assertTrue(pool.awaitTermination(10, TimeUnit.SECONDS));

        assertEquals(threads * perThread, ids.size(), "every allocated ID must be distinct");
        assertTrue(ids.contains("HD-001000"));
    }
}
