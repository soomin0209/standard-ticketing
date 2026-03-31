package com.example.ticket;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SimpleHoldServiceTest {

    @Autowired
    private SimpleHoldService simpleHoldService;

    @Test
    @DisplayName("500개 좌석에 1000명이 동시에 요청했을 때 초과 예매 발생하지 않아야 함")
    void testConcurrentHold() throws InterruptedException {
        int totalSeat = 500;
        simpleHoldService.setInventory(totalSeat);

        int requestCount = 1000;
        ExecutorService executorService = Executors.newFixedThreadPool(32);
        CountDownLatch latch = new CountDownLatch(requestCount);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        for (int i = 0; i < requestCount; i++) {
            executorService.submit(() -> {
                try {
                    boolean isSuccess = simpleHoldService.holdSeat();
                    if (isSuccess) {
                        successCount.incrementAndGet();
                    } else {
                        failCount.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();

        assertThat(successCount.get()).isEqualTo(500);
        assertThat(failCount.get()).isEqualTo(500);

        System.out.println("성공 인원: " + successCount.get());
        System.out.println("실패 인원: " + failCount.get());
    }
}
