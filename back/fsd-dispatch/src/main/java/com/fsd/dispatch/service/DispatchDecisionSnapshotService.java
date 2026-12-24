package com.fsd.dispatch.service;

import com.fsd.dispatch.core.DecisionTrace;
import com.fsd.dispatch.dispatch.DispatchAssignResult;
import com.fsd.dispatch.entity.DispatchDecisionSnapshotEntity;
import com.fsd.order.entity.OrderEntity;
import java.util.List;

public interface DispatchDecisionSnapshotService {

    /** 写选车决策快照（成功失败均留痕），写失败不得影响派单。 */
    void record(OrderEntity order, Long parkId, DecisionTrace trace,
                DispatchAssignResult result, long durationMicros);

    /** 按任务查决策快照列表（时间倒序），覆盖先失败后改派等多次决策。 */
    List<DispatchDecisionSnapshotEntity> latestByTask(Long taskId, int limit);

    /** 按订单取最近若干次决策，用途同上（订单尚未生成任务时仍可回答）。 */
    List<DispatchDecisionSnapshotEntity> latestByOrder(Long orderId, int limit);
}
