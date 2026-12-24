package com.fsd.dispatch.dispatch;

import com.fsd.order.entity.OrderEntity;
import java.util.List;
import java.util.Map;

/** 批量撮合入口：对待派池一次性算成本矩阵决定派车顺序；不做可行性判定，过滤/SOC/MAPF 仍由逐单链路负责。 */
public interface DispatchBatchAssignService {

    BatchAssignOutcome assignOrders(List<OrderEntity> pendingOrders);

    /**
     * 本 tick 撮合指标：algorithm、订单/配对数、贪心基线配对数与总分、savings（仅两侧配对数相同时给出）；
     * planInOrder 为矩阵给出的派车顺序（订单 id → 车辆编码），不保证最终派给它。
     */
    record BatchAssignOutcome(String algorithm,
                              int orders,
                              int matched,
                              int greedyMatched,
                              double totalScore,
                              double greedyTotalScore,
                              Double savings,
                              Map<Long, String> planInOrder) {
    }
}
