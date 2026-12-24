package com.fsd.dispatch.dispatch;

import com.fsd.dispatch.core.RankedCandidate;
import com.fsd.order.entity.OrderEntity;
import java.util.List;

public interface DispatchVehicleAssignService {

    DispatchAssignResult selectBestVehicle(OrderEntity order);

    /** 带撮合算法标识的入口：matchAlgorithm（GREEDY/HUNGARIAN）进决策快照；旧签名保持不变。 */
    DispatchAssignResult selectBestVehicle(OrderEntity order, String matchAlgorithm);

    /** 批量撮合成本矩阵来源：跑完整候选漏斗与打分，不落 MAPF 预约、不写快照、不改状态；与 {@link #selectBestVehicle} 共用判据。 */
    List<RankedCandidate> rankCandidatesForBatch(OrderEntity order);
}
