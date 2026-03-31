package com.example.ticket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SimpleQueueServiceTest {

    @Autowired
    private SimpleQueueService simpleQueueService;

    @BeforeEach
    void setUp() {
        simpleQueueService.clearQueue();
    }

    @Test
    @DisplayName("300명이 동시에 대기열에 등록하는 테스트")
    void testEnterAndGetRank() throws InterruptedException {
        int userCount = 300;
        ExecutorService executorService = Executors.newFixedThreadPool(32);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(userCount);

        for (int i = 0; i < userCount; i++) {
            final String userId = "user_" + i;

            executorService.submit(() -> {
                try {
                    startLatch.await();
                    simpleQueueService.enterQueue(userId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        doneLatch.await();
    }

    @Test
    @DisplayName("입장 테스트")
    void testPopUsers() {
        for (int i = 0; i < 150; i++) {
            simpleQueueService.enterQueue("user_" + i);
        }

        var typedTuples = simpleQueueService.popUsers(100L);

        assertThat(typedTuples).hasSize(100);
        assertThat(simpleQueueService.getMyRank("user_149")).isEqualTo(49L);
    }
}
