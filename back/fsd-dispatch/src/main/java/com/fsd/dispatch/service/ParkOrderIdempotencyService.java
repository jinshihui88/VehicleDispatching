package com.fsd.dispatch.service;

import com.fsd.dispatch.dto.ParkOrderCreateRequest;
import com.fsd.dispatch.vo.ParkOrderCreateResponse;
import jakarta.validation.constraints.NotNull;

/**
 * 移动端下单幂等契约：客户端为每个下单意图生成 idempotencyKey 并在重试时复用。
 * 同键首次成功后重放原响应；请求指纹不同拒 IDEMPOTENCY_KEY_MISMATCH；处理中拒 IDEMPOTENCY_IN_PROGRESS；
 * 首次失败整体回滚并释放键。
 */
public interface ParkOrderIdempotencyService {

    /** 占用幂等键：返回 null 表示首次提交已占用，非 null 为重复提交的原响应（已标记 replayed）。 */
    ParkOrderCreateResponse tryReserve(ParkOrderCreateRequest request, @NotNull Long parkId);

    /** 首次提交成功后写入完成状态与响应快照。 */
    void completeReservation(ParkOrderCreateRequest request, ParkOrderCreateResponse response);
}
