package com.fsd.common.enums;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * 调度任务状态迁移表（唯一事实来源，所有流转须经本表校验）：
 * AUTO_ASSIGN: PENDING/MANUAL_PENDING/ASSIGNING→ASSIGNING；
 * MANUAL_ASSIGN: PENDING/MANUAL_PENDING→ASSIGNED；
 * CANCEL: 非终态→CANCELLED；RETRY: 失败后重派，FAILED 仅由 EXECUTING 进入且为终态；
 * VEHICLE_REPORT: START_EXECUTE ASSIGNED→EXECUTING，FINISH→SUCCESS，REPORT_FAIL→FAILED；
 * UNASSIGN: ASSIGNED→PENDING；REASSIGN: ASSIGNED→ASSIGNED。
 */
public enum DispatchTaskStatus {
    PENDING,
    ASSIGNING,
    ASSIGNED,
    EXECUTING,
    SUCCESS,
    FAILED,
    CANCELLED,
    MANUAL_PENDING;

    /** 允许的目标状态集合（终态为空集）。 */
    private static final Map<DispatchTaskStatus, Set<DispatchTaskStatus>> ALLOWED_TRANSITIONS = Map.of(
            PENDING, EnumSet.of(ASSIGNING, MANUAL_PENDING, CANCELLED),
            MANUAL_PENDING, EnumSet.of(ASSIGNING, MANUAL_PENDING, CANCELLED),
            ASSIGNING, EnumSet.of(ASSIGNED, MANUAL_PENDING, PENDING, CANCELLED),
            // ASSIGNED -> PENDING：人工接管退回重新排队；ASSIGNED -> ASSIGNED：改派换车自环
            ASSIGNED, EnumSet.of(EXECUTING, SUCCESS, CANCELLED, PENDING, ASSIGNED),
            EXECUTING, EnumSet.of(SUCCESS, FAILED, CANCELLED),
            SUCCESS, EnumSet.noneOf(DispatchTaskStatus.class),
            FAILED, EnumSet.noneOf(DispatchTaskStatus.class),
            CANCELLED, EnumSet.noneOf(DispatchTaskStatus.class)
    );

    /** 当前状态是否允许流转到目标状态。 */
    public boolean canTransitionTo(DispatchTaskStatus target) {
        return ALLOWED_TRANSITIONS.getOrDefault(this, EnumSet.noneOf(DispatchTaskStatus.class)).contains(target);
    }

    /** 当前状态允许的全部目标状态（只读视图）。 */
    public Set<DispatchTaskStatus> allowedNextStatuses() {
        return ALLOWED_TRANSITIONS.getOrDefault(this, EnumSet.noneOf(DispatchTaskStatus.class));
    }
}
