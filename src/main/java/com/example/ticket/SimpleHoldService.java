package com.example.ticket;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SimpleHoldService {

    private final StringRedisTemplate redisTemplate;
    private static final String INVENTORY_KEY = "train:seat:remaining";

    // 재고 조회한 후 0보다 크면 재고를 1 감소, 아니면 -1 반환
    /*
    Long seat = 500L;
    if (seat > 0) {
        seat -= 1;
    } else if (seat < 0) {
        return -1;
    }
    */
    private static final String HOLD_SCRIPT = """
            local inv = tonumber(redis.call('GET', KEYS[1]))
            if not inv or inv <= 0 then
                return -1
            end
            return redis.call('DECR', KEYS[1])
            """;

    public boolean holdSeat() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(HOLD_SCRIPT, Long.class);
        Long result = redisTemplate.execute(script, List.of(INVENTORY_KEY));

        return result >= 0;
    }

    public void setInventory(int count) {
        redisTemplate.opsForValue().set(INVENTORY_KEY, String.valueOf(count));
    }

    public String getRemainingInventory() {
        return redisTemplate.opsForValue().get(INVENTORY_KEY);
    }
}
