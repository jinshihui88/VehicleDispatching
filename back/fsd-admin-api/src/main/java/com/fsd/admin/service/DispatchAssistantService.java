package com.fsd.admin.service;

import com.fsd.admin.vo.AdminAssistantBriefingResponse;
import com.fsd.admin.vo.AdminAssistantDecisionExplanationResponse;
import com.fsd.admin.vo.AdminAssistantDigestResponse;
import java.time.LocalDate;

/**
 * 只读调度助手：复用既有分析服务解释决策快照、生成摘要与日报。
 * 不提供派车、重派、阈值修改等确定性写操作，控制器仅暴露 GET。
 */
public interface DispatchAssistantService {

    AdminAssistantBriefingResponse getBriefing(String period, Long parkId);

    AdminAssistantDecisionExplanationResponse explainDecision(Long orderId);

    AdminAssistantDigestResponse getDigest(LocalDate date, Long parkId);
}
