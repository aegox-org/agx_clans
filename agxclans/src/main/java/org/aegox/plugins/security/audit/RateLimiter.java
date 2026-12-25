package org.aegox.plugins.security.audit;

import org.aegox.plugins.core.Main;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimiter {

    private final Main plugin;
    private final Map<String, Deque<Long>> commandTimestamps = new ConcurrentHashMap<>();
    private final Map<String, Long> cooldowns = new ConcurrentHashMap<>();

    public RateLimiter(Main plugin) {
        this.plugin = plugin;
    }

    public boolean canExecute(String playerId, String command, int maxPerMinute) {
        String key = playerId + ":" + command;
        long now = System.currentTimeMillis();

        Deque<Long> timestamps = commandTimestamps.computeIfAbsent(key, k -> new LinkedList<>());
        while (!timestamps.isEmpty() && timestamps.peekFirst() < now - 60000) {
            timestamps.pollFirst();
        }

        if (timestamps.size() >= maxPerMinute) {
            return false;
        }

        timestamps.addLast(now);
        return true;
    }

    public void setCooldown(String playerId, String command, long seconds) {
        String key = playerId + ":" + command;
        cooldowns.put(key, System.currentTimeMillis() + (seconds * 1000));
    }

    public boolean isOnCooldown(String playerId, String command) {
        String key = playerId + ":" + command;
        Long expiry = cooldowns.get(key);
        if (expiry == null) return false;
        if (System.currentTimeMillis() > expiry) {
            cooldowns.remove(key);
            return false;
        }
        return true;
    }

    public long getRemainingCooldown(String playerId, String command) {
        String key = playerId + ":" + command;
        Long expiry = cooldowns.get(key);
        if (expiry == null) return 0;
        return Math.max(0, expiry - System.currentTimeMillis());
    }
}
