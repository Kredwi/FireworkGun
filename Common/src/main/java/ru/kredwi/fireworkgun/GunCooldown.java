package ru.kredwi.fireworkgun;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.Getter;
import org.jspecify.annotations.NonNull;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

public class GunCooldown {
    @Getter
    private final int cooldown;
    private final Cache<@NonNull UUID, Long> caches;

    public GunCooldown(int cooldown) {
        this.cooldown = cooldown;
        this.caches = Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofMillis(cooldown))
                .build();
    }

    public void updateCooldown(UUID playerId) {
        caches.put(playerId, System.currentTimeMillis() + cooldown);
    }

    public boolean isExpired(UUID playerId) {
        return Optional.ofNullable(caches.getIfPresent(playerId))
                .filter(time -> time > System.currentTimeMillis())
                .isEmpty();
    }

    public long getRemainingTime(UUID playerId) {
        Long time = caches.getIfPresent(playerId);
        return time == null ? 0L : Math.max(time - System.currentTimeMillis(), 0L);
    }

}
