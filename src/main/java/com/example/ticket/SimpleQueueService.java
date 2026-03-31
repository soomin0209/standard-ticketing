package com.example.ticket;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class SimpleQueueService {

    private final StringRedisTemplate redisTemplate;
    private static final String SEQUENCE_KEY = "train:waiting:seq";
    private static final String QUEUE_KEY = "train:waiting:queue";

    // 1-1 대기열 등록
    public void enterQueue(String userId) {
        Long increment = redisTemplate.opsForValue().increment(SEQUENCE_KEY);

        if (increment != null) {
            redisTemplate.opsForZSet().add(QUEUE_KEY, userId, increment);
        }
    }

    // 1-2 현재 내 위치 찾기
    public Long getMyRank(String userId) {
        return redisTemplate.opsForZSet().rank(QUEUE_KEY, userId);
    }

    // 1-3 앞에서부터 N명씩 입장 처리
    public Set<ZSetOperations.TypedTuple<String>> popUsers(Long count) {
        return redisTemplate.opsForZSet().popMin(QUEUE_KEY, count);
    }

    // 1-4 테스트용 Redis를 비워주는 메서드
    public void clearQueue() {
        redisTemplate.delete(QUEUE_KEY);
        redisTemplate.delete(SEQUENCE_KEY);
    }
}
