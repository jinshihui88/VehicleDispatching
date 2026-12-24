package com.fsd.dispatch.vo;

import java.util.List;
import lombok.Builder;
import lombok.Data;

/** 整园订单快照返回包：列表来自候选窗而非全表，故带总数等元信息以区分"就这些"与"窗内只看到这些"；历史单走报表接口。 */
@Data
@Builder
public class ParkOrderSnapshotListResponse {

    private List<ParkOrderSnapshotResponse> items;

    /** true = 候选窗已用满，园区内可能还有匹配的单没出现在 {@code items} 里。 */
    private boolean truncated;
}
