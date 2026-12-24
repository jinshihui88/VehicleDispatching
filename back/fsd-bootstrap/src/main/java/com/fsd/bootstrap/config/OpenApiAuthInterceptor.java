package com.fsd.bootstrap.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fsd.common.exception.BusinessException;
import com.fsd.dispatch.entity.ExternalApiKeyEntity;
import com.fsd.dispatch.mapper.ExternalApiKeyMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** 开放接口鉴权：校验 X-Api-Key（ACTIVE 且未删除）、按 Key 分钟限流并更新调用统计，通过后写入请求属性。 */
@Component
public class OpenApiAuthInterceptor implements HandlerInterceptor {

    private final ExternalApiKeyMapper apiKeyMapper;
    // TODO(B007)：单实例限流器 —— 计数器只保存在当前 JVM 内。
    // 多实例部署必须迁移到 Redis（如 INCR + EXPIRE 或 Lua 滑动窗口），
    // 让限流状态在节点间共享。
    private final Map<String, RateWindow> rateWindows = new ConcurrentHashMap<>();

    /**
     * 构造注入外部 API Key 的数据访问对象。
     *
     * @param apiKeyMapper 外部 API Key 表（t_external_api_key）的 Mapper
     */
    public OpenApiAuthInterceptor(ExternalApiKeyMapper apiKeyMapper) {
        this.apiKeyMapper = apiKeyMapper;
    }

    /** 校验 X-Api-Key、限流并记录调用统计；失败抛
     * OPEN_API_KEY_REQUIRED / OPEN_API_KEY_INVALID / OPEN_API_RATE_LIMIT。 */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // SEC-04 修复：API Key 只能通过 X-Api-Key 请求头传递。
        // 拒绝查询字符串中的凭据，因为它们会泄露到访问日志、
        // 浏览器历史和 Referer 头中。
        String apiKey = request.getHeader("X-Api-Key");
        if (apiKey == null || apiKey.isBlank()) {
            throw new BusinessException("OPEN_API_KEY_REQUIRED", "缺少 API Key (请通过 X-Api-Key 请求头传递)");
        }
        ExternalApiKeyEntity entity = apiKeyMapper.selectOne(new LambdaQueryWrapper<ExternalApiKeyEntity>()
                .eq(ExternalApiKeyEntity::getApiKey, apiKey)
                .eq(ExternalApiKeyEntity::getDeleted, 0)
                .eq(ExternalApiKeyEntity::getStatus, "ACTIVE"));
        if (entity == null) {
            throw new BusinessException("OPEN_API_KEY_INVALID", "API Key 无效");
        }
        checkRateLimit(entity);
        // SEC-18 修复：对 lastUsedAt/totalCalls 的数据库写入做节流。
        // 每个 Key 每分钟最多更新一次，避免高并发下每个请求都写库造成瓶颈。
        long now = System.currentTimeMillis();
        Long lastUsedMs = entity.getLastUsedAt() == null ? null
                : entity.getLastUsedAt().toEpochSecond(java.time.ZoneOffset.UTC) * 1000L;
        if (lastUsedMs == null || (now - lastUsedMs) >= 60_000L) {
            entity.setTotalCalls((entity.getTotalCalls() == null ? 0L : entity.getTotalCalls()) + 1);
            entity.setLastUsedAt(LocalDateTime.now());
            apiKeyMapper.updateById(entity);
        }
        request.setAttribute("openApiKeyId", entity.getId());
        request.setAttribute("openApiKeyName", entity.getKeyName());
        return true;
    }

    /** 按分钟固定窗口限流（keyId + epoch 分钟，默认 120 次/分），超限累加 rateLimitHits 并抛异常。 */
    private void checkRateLimit(ExternalApiKeyEntity entity) {
        int limit = entity.getRateLimitPerMinute() == null ? 120 : entity.getRateLimitPerMinute();
        long minute = System.currentTimeMillis() / 60_000L;
        String key = entity.getId() + ":" + minute;
        // 通过 compute 原子地创建或复用窗口：避免 computeIfAbsent + put 的竞态，
        // 并保证并发线程看到同一个时间窗口。
        RateWindow window = rateWindows.compute(key, (k, existing) ->
                (existing != null && existing.minute == minute) ? existing : new RateWindow(minute));
        if (window.count.incrementAndGet() > limit) {
            long hits = entity.getRateLimitHits() == null ? 0L : entity.getRateLimitHits().longValue();
            entity.setRateLimitHits(hits + 1);
            apiKeyMapper.updateById(entity);
            throw new BusinessException("OPEN_API_RATE_LIMIT", "API 调用超过限流");
        }
        cleanupExpiredWindows(minute);
    }

    /** 清理已翻篇的限流窗口，窗口数达 128 时触发，避免 Map 无限增长。 */
    private void cleanupExpiredWindows(long currentMinute) {
        // 控制内存占用：丢弃已经翻过分钟的窗口。仅当 Map 中
        // 积累了足够多的过期条目时才触发清理。
        if (rateWindows.size() < 128) {
            return;
        }
        rateWindows.entrySet().removeIf(entry -> entry.getValue().minute < currentMinute);
    }

    /**
     * 单个限流窗口：记录所属分钟与已计数次数。
     */
    private static class RateWindow {
        private final long minute;
        private final AtomicInteger count = new AtomicInteger(0);

        /**
         * 创建指定分钟的限流窗口，计数从 0 开始。
         *
         * @param minute 该窗口所属的分钟数（epoch 分钟）
         */
        private RateWindow(long minute) {
            this.minute = minute;
        }
    }
}
