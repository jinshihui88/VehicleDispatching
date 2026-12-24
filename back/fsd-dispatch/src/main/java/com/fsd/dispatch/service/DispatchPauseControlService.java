package com.fsd.dispatch.service;

import java.time.LocalDateTime;

public interface DispatchPauseControlService {

    boolean isDispatchPaused(Long parkId);

    /** 置暂停/恢复：暂停必须给原因，恢复可空（沿用上一条原因）；operator 须服务端从会话取得，禁请求体透传。 */
    void setDispatchPaused(Long parkId, boolean paused, String reason, String operator);

    boolean isGlobalDispatchPaused();

    /** 生效中的暂停是哪一档、谁下的、因为什么。 */
    PauseState pauseState(Long parkId);

    record PauseState(boolean paused, String reason, String pausedBy, LocalDateTime pausedAt) {
    }
}
