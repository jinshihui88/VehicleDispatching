package com.fsd.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fsd.admin.dto.AdminExceptionQueryRequest;
import com.fsd.admin.dto.AdminOrderQueryRequest;
import com.fsd.admin.dto.AdminTaskQueryRequest;
import com.fsd.admin.dto.AdminBatchTaskRequest;
import com.fsd.admin.dto.AdminTaskCancelRequest;
import com.fsd.admin.dto.AdminTaskManualAssignRequest;
import com.fsd.admin.dto.AdminVehicleQueryRequest;
import com.fsd.admin.service.BatchTaskAdminService;
import com.fsd.admin.service.TaskPriorityAdminService;
import com.fsd.admin.auth.AdminAuthContext;
import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.dto.AdminDispatchExceptionResolveRequest;
import com.fsd.admin.dto.AdminDispatchExceptionBatchResolveRequest;
import com.fsd.admin.service.AdminAuthService;
import com.fsd.admin.service.AdminDashboardService;
import com.fsd.admin.service.AdminParkScopeService;
import com.fsd.admin.service.AdminQueryFacadeService;
import com.fsd.admin.vo.AdminBatchTaskResultResponse;
import com.fsd.admin.vo.AdminDashboardSummaryResponse;
import com.fsd.common.exception.BusinessException;
import com.fsd.common.model.PageResponse;
import com.fsd.common.model.ApiResponse;
import com.fsd.dispatch.vo.DispatchExceptionListItemResponse;
import com.fsd.dispatch.vo.DispatchInterventionQueueResponse;
import com.fsd.dispatch.vo.DispatchWorkbenchResponse;
import com.fsd.dispatch.dto.ParkOrderCreateRequest;
import com.fsd.dispatch.entity.ParkEntity;
import com.fsd.dispatch.mapper.ParkMapper;
import com.fsd.dispatch.service.DispatchAdminQueryService;
import com.fsd.dispatch.service.DispatchExceptionService;
import com.fsd.dispatch.dto.DispatchTaskManualAssignRequest;
import com.fsd.dispatch.entity.DispatchExceptionRecordEntity;
import com.fsd.dispatch.entity.DispatchTaskEntity;
import com.fsd.dispatch.mapper.DispatchTaskMapper;
import com.fsd.dispatch.service.DispatchTaskService;
import com.fsd.dispatch.vo.DispatchTaskAssignResponse;
import com.fsd.dispatch.service.MobileOrderAuthService;
import com.fsd.dispatch.service.ParkPilotCommandService;
import com.fsd.dispatch.service.ParkPilotService;
import com.fsd.dispatch.vo.DispatchTaskDetailResponse;
import com.fsd.dispatch.vo.DispatchTaskListItemResponse;
import com.fsd.dispatch.geo.CoordinateTransformService;
import com.fsd.dispatch.vo.GeoCalibrationPointResponse;
import com.fsd.dispatch.vo.GeoTransformResponse;
import com.fsd.dispatch.vo.ParkGeofenceResponse;
import com.fsd.dispatch.vo.ParkLayoutResponse;
import com.fsd.dispatch.vo.ParkOverviewResponse;
import com.fsd.dispatch.vo.ParkOrderCreateResponse;
import com.fsd.dispatch.vo.ParkOrderSnapshotListResponse;
import com.fsd.dispatch.vo.ParkResponse;
import com.fsd.dispatch.vo.ParkStationResponse;
import com.fsd.dispatch.vo.ParkTrackResponse;
import com.fsd.dispatch.vo.ParkVehicleSnapshotResponse;
import com.fsd.admin.auth.AdminAction;
import com.fsd.admin.auth.AdminPermissionService;
import com.fsd.admin.auth.AdminResource;
import com.fsd.dispatch.vo.TaskTimelineResponse;
import com.fsd.order.service.OrderAdminQueryService;
import com.fsd.order.service.OrderStateService;
import com.fsd.admin.service.OrderAdminDetailService;
import com.fsd.admin.service.TaskAdminDetailService;
import com.fsd.admin.service.VehicleDetailEnrichmentService;
import com.fsd.order.service.OrderQueryService;
import com.fsd.order.vo.OrderAdminListItemResponse;
import com.fsd.order.vo.OrderDetailResponse;
import com.fsd.vehicle.service.VehicleAdminQueryService;
import com.fsd.vehicle.vo.VehicleAdminDetailResponse;
import com.fsd.vehicle.vo.VehicleAdminListItemResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "调度管理", description = "看板、工作台、任务池、园区试点与订单查询")
@SecurityRequirement(name = "adminToken")
public class AdminDispatchController {

    private final OrderAdminQueryService orderAdminQueryService;
    private final OrderStateService orderStateService;

    private final OrderAdminDetailService orderAdminDetailService;
    private final TaskAdminDetailService taskAdminDetailService;
    private final DispatchAdminQueryService dispatchAdminQueryService;
    private final DispatchTaskService dispatchTaskService;
    private final DispatchExceptionService dispatchExceptionService;
    private final AdminDashboardService adminDashboardService;
    private final AdminParkScopeService adminParkScopeService;
    private final DispatchTaskMapper dispatchTaskMapper;
    private final AdminQueryFacadeService adminQueryFacadeService;
    private final VehicleAdminQueryService vehicleAdminQueryService;
    private final ParkPilotService parkPilotService;
    private final ParkPilotCommandService parkPilotCommandService;
    private final BatchTaskAdminService batchTaskAdminService;
    private final TaskPriorityAdminService taskPriorityAdminService;
    private final MobileOrderAuthService mobileOrderAuthService;
    private final AdminAuthService adminAuthService;
    private final CoordinateTransformService coordinateTransformService;
    private final ParkMapper parkMapper;
    private final AdminPermissionService adminPermissionService;
    private final VehicleDetailEnrichmentService vehicleDetailEnrichmentService;

    public AdminDispatchController(OrderAdminQueryService orderAdminQueryService,
                                   OrderQueryService orderQueryService,
                                   OrderStateService orderStateService,
                                   OrderAdminDetailService orderAdminDetailService,
                                   TaskAdminDetailService taskAdminDetailService,
                                   DispatchAdminQueryService dispatchAdminQueryService,
                                   DispatchTaskService dispatchTaskService,
                                   DispatchExceptionService dispatchExceptionService,
                                   AdminDashboardService adminDashboardService,
                                   AdminParkScopeService adminParkScopeService,
                                   DispatchTaskMapper dispatchTaskMapper,
                                   AdminQueryFacadeService adminQueryFacadeService,
                                   VehicleAdminQueryService vehicleAdminQueryService,
                                   ParkPilotService parkPilotService,
                                   ParkPilotCommandService parkPilotCommandService,
                                   BatchTaskAdminService batchTaskAdminService,
                                   TaskPriorityAdminService taskPriorityAdminService,
                                   MobileOrderAuthService mobileOrderAuthService,
                                   AdminAuthService adminAuthService,
                                   CoordinateTransformService coordinateTransformService,
                                   ParkMapper parkMapper,
                                   AdminPermissionService adminPermissionService,
                                   VehicleDetailEnrichmentService vehicleDetailEnrichmentService) {
        this.orderAdminQueryService = orderAdminQueryService;
        this.orderStateService = orderStateService;
        this.orderAdminDetailService = orderAdminDetailService;
        this.taskAdminDetailService = taskAdminDetailService;
        this.dispatchAdminQueryService = dispatchAdminQueryService;
        this.dispatchTaskService = dispatchTaskService;
        this.dispatchExceptionService = dispatchExceptionService;
        this.adminDashboardService = adminDashboardService;
        this.adminParkScopeService = adminParkScopeService;
        this.dispatchTaskMapper = dispatchTaskMapper;
        this.adminQueryFacadeService = adminQueryFacadeService;
        this.vehicleAdminQueryService = vehicleAdminQueryService;
        this.parkPilotService = parkPilotService;
        this.parkPilotCommandService = parkPilotCommandService;
        this.batchTaskAdminService = batchTaskAdminService;
        this.taskPriorityAdminService = taskPriorityAdminService;
        this.mobileOrderAuthService = mobileOrderAuthService;
        this.adminAuthService = adminAuthService;
        this.coordinateTransformService = coordinateTransformService;
        this.parkMapper = parkMapper;
        this.adminPermissionService = adminPermissionService;
        this.vehicleDetailEnrichmentService = vehicleDetailEnrichmentService;
    }

    @GetMapping("/orders")
    @Operation(summary = "查询全部订单")
    public ApiResponse<List<OrderAdminListItemResponse>> listOrders(
        @RequestParam(required = false) Long parkId, HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(parkId == null
                ? orderAdminQueryService.listOrders()
                : orderAdminQueryService.listOrders(parkId));
    }

    /** Compatibility overload for internal callers using the default/all scope. */
    public ApiResponse<List<OrderAdminListItemResponse>> listOrders(HttpServletRequest request) {
        return listOrders(null, request);
    }

    @PostMapping("/orders/query")
    @Operation(summary = "分页筛选查询订单")
    public ApiResponse<PageResponse<OrderAdminListItemResponse>> queryOrders(
            @Valid @RequestBody AdminOrderQueryRequest body,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(adminQueryFacadeService.queryOrders(body));
    }

    @GetMapping("/orders/{orderId}")
    @Operation(summary = "获取订单详情")
    public ApiResponse<OrderDetailResponse> getOrderDetail(@PathVariable Long orderId,
                                                           @RequestParam(required = false) Long parkId,
                                                           HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        ensureOrderPark(orderId, parkId);
        return ApiResponse.success(orderAdminDetailService.getEnrichedDetail(orderId));
    }

    public ApiResponse<OrderDetailResponse> getOrderDetail(Long orderId, HttpServletRequest request) {
        return getOrderDetail(orderId, null, request);
    }

    @PostMapping("/orders/{orderId}/cancel")
    @Operation(summary = "取消订单")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "订单已取消"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<Void> cancelOrder(@PathVariable Long orderId,
                                         @RequestBody(required = false) AdminTaskCancelRequest body,
                                         HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        orderStateService.markCancelled(orderId);
        return ApiResponse.success(null);
    }

    @GetMapping("/tasks")
    @Operation(summary = "查询全部调度任务")
    public ApiResponse<List<DispatchTaskListItemResponse>> listTasks(
        @RequestParam(required = false) Long parkId, HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(parkId == null
                ? dispatchAdminQueryService.listTasks()
                : dispatchAdminQueryService.listTasks(parkId));
    }

    public ApiResponse<List<DispatchTaskListItemResponse>> listTasks(HttpServletRequest request) {
        return listTasks(null, request);
    }

    @PostMapping("/tasks/query")
    @Operation(summary = "分页筛选查询任务")
    public ApiResponse<PageResponse<DispatchTaskListItemResponse>> queryTasks(
            @Valid @RequestBody AdminTaskQueryRequest body,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(adminQueryFacadeService.queryTasks(body));
    }

    @GetMapping("/tasks/{taskId}")
    @Operation(summary = "获取任务详情")
    public ApiResponse<DispatchTaskDetailResponse> getTaskDetail(@PathVariable Long taskId,
                                                                 @RequestParam(required = false) Long parkId,
                                                                 HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.TASK, AdminAction.READ);
        DispatchTaskDetailResponse detail = taskAdminDetailService.getEnrichedDetail(taskId);
        ensureOrderPark(detail.getOrderId(), parkId);
        return ApiResponse.success(detail);
    }

    public ApiResponse<DispatchTaskDetailResponse> getTaskDetail(Long taskId, HttpServletRequest request) {
        return getTaskDetail(taskId, null, request);
    }

    @GetMapping("/tasks/{taskId}/timeline")
    @Operation(summary = "获取统一任务时间线", description = "订单创建、派车、车辆回报、执行、异常、重试、改派、取消和完成事件的统一时间线（路线图 3.2）")
    public ApiResponse<TaskTimelineResponse> getTaskTimeline(@PathVariable Long taskId,
                                                             @RequestParam(required = false) Long parkId,
                                                             HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.TASK, AdminAction.READ);
        TaskTimelineResponse timeline = dispatchAdminQueryService.getTaskTimeline(taskId);
        ensureTaskPark(taskId, parkId);
        return ApiResponse.success(timeline);
    }

    @PostMapping("/tasks/{taskId}/auto-assign")
    @Operation(summary = "为任务自动派车")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回派车结果"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "没有可用车辆"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<DispatchTaskAssignResponse> autoAssignTask(@PathVariable Long taskId,
                                                                  @RequestParam(required = false) Long parkId,
                                                                  HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.TASK, AdminAction.ASSIGN);
        ensureTaskPark(taskId, parkId);
        return ApiResponse.success(dispatchTaskService.autoAssignTask(taskId));
    }

    public ApiResponse<DispatchTaskAssignResponse> autoAssignTask(Long taskId, HttpServletRequest request) {
        return autoAssignTask(taskId, null, request);
    }

    @PostMapping("/tasks/{taskId}/manual-assign")
    @Operation(summary = "为任务手动派车")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回派车结果"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<DispatchTaskAssignResponse> manualAssignTask(@PathVariable Long taskId,
                                                                    @Valid @RequestBody AdminTaskManualAssignRequest request,
                                                                    @RequestParam(required = false) Long parkId,
                                                                    HttpServletRequest httpRequest) {
        adminPermissionService.check(httpRequest, AdminResource.TASK, AdminAction.ASSIGN);
        ensureTaskPark(taskId, parkId);
        DispatchTaskManualAssignRequest assignRequest = new DispatchTaskManualAssignRequest();
        assignRequest.setVehicleId(request.getVehicleId());
        OperatorIdentity operator = resolveOperator(httpRequest);
        assignRequest.setOperatorId(operator.id());
        assignRequest.setOperatorName(operator.name());
        assignRequest.setRemark(request.getRemark());
        return ApiResponse.success(dispatchTaskService.manualAssignTask(taskId, assignRequest));
    }

    public ApiResponse<DispatchTaskAssignResponse> manualAssignTask(Long taskId,
                                                                      AdminTaskManualAssignRequest request,
                                                                      HttpServletRequest httpRequest) {
        return manualAssignTask(taskId, request, null, httpRequest);
    }

    @PostMapping("/tasks/{taskId}/cancel")
    @Operation(summary = "取消任务")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "任务已取消"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<DispatchTaskAssignResponse> cancelTask(@PathVariable Long taskId,
                                                                @RequestBody(required = false) AdminTaskCancelRequest body,
                                                                @RequestParam(required = false) Long parkId,
                                                                HttpServletRequest httpRequest) {
        adminPermissionService.check(httpRequest, AdminResource.TASK, AdminAction.CANCEL);
        ensureTaskPark(taskId, parkId);
        OperatorIdentity operator = resolveOperator(httpRequest);
        String remark = body != null ? body.getRemark() : null;
        return ApiResponse.success(dispatchTaskService.cancelTask(taskId, operator.id(), operator.name(), remark));
    }

    public ApiResponse<DispatchTaskAssignResponse> cancelTask(Long taskId,
                                                                AdminTaskCancelRequest body,
                                                                HttpServletRequest httpRequest) {
        return cancelTask(taskId, body, null, httpRequest);
    }

    @PostMapping("/tasks/{taskId}/reassign")
    @Operation(summary = "将任务改派给其他车辆")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回改派结果"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<DispatchTaskAssignResponse> reassignTask(@PathVariable Long taskId,
                                                                @Valid @RequestBody AdminTaskManualAssignRequest request,
                                                                @RequestParam(required = false) Long parkId,
                                                                HttpServletRequest httpRequest) {
        adminPermissionService.check(httpRequest, AdminResource.TASK, AdminAction.ASSIGN);
        ensureTaskPark(taskId, parkId);
        DispatchTaskManualAssignRequest assignRequest = new DispatchTaskManualAssignRequest();
        assignRequest.setVehicleId(request.getVehicleId());
        OperatorIdentity operator = resolveOperator(httpRequest);
        assignRequest.setOperatorId(operator.id());
        assignRequest.setOperatorName(operator.name());
        assignRequest.setRemark(request.getRemark());
        return ApiResponse.success(dispatchTaskService.reassignTask(taskId, assignRequest));
    }

    public ApiResponse<DispatchTaskAssignResponse> reassignTask(Long taskId,
                                                                AdminTaskManualAssignRequest request,
                                                                HttpServletRequest httpRequest) {
        return reassignTask(taskId, request, null, httpRequest);
    }

    @PostMapping("/tasks/{taskId}/bump-priority")
    @Operation(summary = "提升任务优先级")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "优先级已提升"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<Void> bumpTaskPriority(@PathVariable Long taskId,
                                              @RequestParam(required = false) Long parkId,
                                              HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.TASK, AdminAction.ASSIGN);
        ensureTaskPark(taskId, parkId);
        taskPriorityAdminService.bumpTaskPriority(taskId);
        return ApiResponse.success(null);
    }

    public ApiResponse<Void> bumpTaskPriority(Long taskId, HttpServletRequest request) {
        return bumpTaskPriority(taskId, null, request);
    }

    @PostMapping("/tasks/batch/auto-assign")
    @Operation(summary = "批量自动派车")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回批量处理结果"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminBatchTaskResultResponse> batchAutoAssign(@Valid @RequestBody AdminBatchTaskRequest request,
                                                                     HttpServletRequest httpRequest) {
        adminPermissionService.check(httpRequest, AdminResource.TASK, AdminAction.ASSIGN);
        ensureBatchTaskPark(request);
        OperatorIdentity operator = resolveOperator(httpRequest);
        return ApiResponse.success(batchTaskAdminService.batchAutoAssign(request, operator.id(), operator.name()));
    }

    @PostMapping("/tasks/batch/cancel")
    @Operation(summary = "批量取消任务")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回批量处理结果"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminBatchTaskResultResponse> batchCancel(@Valid @RequestBody AdminBatchTaskRequest request,
                                                                 HttpServletRequest httpRequest) {
        adminPermissionService.check(httpRequest, AdminResource.TASK, AdminAction.CANCEL);
        ensureBatchTaskPark(request);
        OperatorIdentity operator = resolveOperator(httpRequest);
        return ApiResponse.success(batchTaskAdminService.batchCancel(request, operator.id(), operator.name()));
    }

    @PostMapping("/tasks/batch/reassign")
    @Operation(summary = "批量改派任务")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回批量处理结果"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminBatchTaskResultResponse> batchReassign(@Valid @RequestBody AdminBatchTaskRequest request,
                                                                   HttpServletRequest httpRequest) {
        adminPermissionService.check(httpRequest, AdminResource.TASK, AdminAction.ASSIGN);
        ensureBatchTaskPark(request);
        OperatorIdentity operator = resolveOperator(httpRequest);
        return ApiResponse.success(batchTaskAdminService.batchReassign(request, operator.id(), operator.name()));
    }

    @PostMapping("/tasks/batch/unassign")
    @Operation(summary = "批量取消任务派车")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回批量处理结果"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminBatchTaskResultResponse> batchUnassign(@Valid @RequestBody AdminBatchTaskRequest request,
                                                                   HttpServletRequest httpRequest) {
        adminPermissionService.check(httpRequest, AdminResource.TASK, AdminAction.CANCEL);
        ensureBatchTaskPark(request);
        OperatorIdentity operator = resolveOperator(httpRequest);
        return ApiResponse.success(batchTaskAdminService.batchUnassign(request, operator.id(), operator.name()));
    }

    @GetMapping("/exceptions")
    @Operation(summary = "查询调度异常列表")
    public ApiResponse<List<DispatchExceptionListItemResponse>> listExceptions(
        @RequestParam(required = false) Long parkId, HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(parkId == null
                ? dispatchAdminQueryService.listExceptions()
                : dispatchAdminQueryService.listExceptions(parkId));
    }

    public ApiResponse<List<DispatchExceptionListItemResponse>> listExceptions(HttpServletRequest request) {
        return listExceptions(null, request);
    }

    @PostMapping("/exceptions/query")
    @Operation(summary = "分页查询异常")
    public ApiResponse<PageResponse<DispatchExceptionListItemResponse>> queryExceptions(
            @Valid @RequestBody AdminExceptionQueryRequest body,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(adminQueryFacadeService.queryExceptions(body));
    }

    @GetMapping("/dispatch/intervention-queue")
    @Operation(summary = "获取人工介入队列", description = "等待人工介入的任务与异常")
    public ApiResponse<DispatchInterventionQueueResponse> getInterventionQueue(
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(dispatchAdminQueryService.getInterventionQueue(parkId));
    }

    @PostMapping("/dispatch/task-pool/query")
    @Operation(summary = "服务端分页查询任务池")
    public ApiResponse<PageResponse<DispatchTaskListItemResponse>> queryTaskPool(
            @Valid @RequestBody AdminTaskQueryRequest body,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(adminQueryFacadeService.queryTasks(body));
    }

    @GetMapping("/dispatch/workbench")
    @Operation(summary = "调度工作台概览", description = "为工作台界面实时提供任务池、车辆状态与站点汇总")
    public ApiResponse<DispatchWorkbenchResponse> getDispatchWorkbench(
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(dispatchAdminQueryService.getWorkbench(parkId));
    }

    @PostMapping("/exceptions/{exceptionId}/resolve")
    @Operation(summary = "处理调度异常")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "异常已处理"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<Void> resolveException(@PathVariable Long exceptionId,
                                              @Valid @RequestBody AdminDispatchExceptionResolveRequest request,
                                              HttpServletRequest httpRequest) {
        AdminAuthSupport.requireAuth(httpRequest);
        DispatchExceptionRecordEntity exception = dispatchExceptionService.getException(exceptionId);
        if (exception == null) {
            throw new BusinessException("DISPATCH_EXCEPTION_NOT_FOUND", "Dispatch exception not found");
        }
        if ("RESOLVED".equals(exception.getExceptionStatus())) {
            throw new BusinessException("DISPATCH_EXCEPTION_ALREADY_RESOLVED", "Dispatch exception already resolved");
        }
        if ("REASSIGN".equals(request.getAction())) {
            if (request.getVehicleId() == null) {
                throw new BusinessException("DISPATCH_EXCEPTION_VEHICLE_REQUIRED", "Reassign action requires vehicleId");
            }
            DispatchTaskManualAssignRequest assignRequest = new DispatchTaskManualAssignRequest();
            assignRequest.setVehicleId(request.getVehicleId());
            assignRequest.setOperatorId(request.getResolverId());
            assignRequest.setOperatorName(request.getResolverName());
            assignRequest.setRemark(request.getRemark());
            dispatchTaskService.reassignTask(exception.getTaskId(), assignRequest);
        }
        dispatchExceptionService.resolveException(exceptionId, request.toDispatchRequest());
        return ApiResponse.success(null);
    }

    @PostMapping("/exceptions/batch-resolve")
    @Operation(summary = "批量处理调度异常")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "异常已批量处理"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<Void> batchResolveExceptions(@Valid @RequestBody AdminDispatchExceptionBatchResolveRequest request,
                                                    HttpServletRequest httpRequest) {
        AdminAuthSupport.requireAuth(httpRequest);
        dispatchExceptionService.resolveExceptions(request.getExceptionIds(), request.toDispatchRequest());
        return ApiResponse.success(null);
    }

    @GetMapping("/vehicles")
    @Operation(summary = "查询全部车辆")
    public ApiResponse<List<VehicleAdminListItemResponse>> listVehicles(
        @RequestParam(required = false) Long parkId, HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.VEHICLE, AdminAction.READ);
        return ApiResponse.success(parkId == null
                ? vehicleAdminQueryService.listVehicles()
                : vehicleAdminQueryService.listVehicles(parkId));
    }

    public ApiResponse<List<VehicleAdminListItemResponse>> listVehicles(HttpServletRequest request) {
        return listVehicles(null, request);
    }

    @PostMapping("/vehicles/query")
    @Operation(summary = "分页筛选查询车辆")
    public ApiResponse<PageResponse<VehicleAdminListItemResponse>> queryVehicles(
            @Valid @RequestBody AdminVehicleQueryRequest body,
            HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.VEHICLE, AdminAction.READ);
        return ApiResponse.success(adminQueryFacadeService.queryVehicles(body));
    }

    @GetMapping("/vehicles/{vehicleId}")
    @Operation(summary = "获取车辆详情")
    public ApiResponse<VehicleAdminDetailResponse> getVehicleDetail(@PathVariable Long vehicleId,
                                                                    @RequestParam(required = false) Long parkId,
                                                                    HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.VEHICLE, AdminAction.READ);
        VehicleAdminDetailResponse detail = vehicleAdminQueryService.getVehicleDetail(vehicleId);
        // 路线执行上下文：最近审计路线 ID/地图版本/偏航距离 + 最近道路节点（路线图 5.2）
        if (detail != null && detail.getVehicleId() != null) {
            vehicleDetailEnrichmentService.enrich(detail.getVehicleId(), detail);
        }
        if (parkId != null && !parkId.equals(detail.getParkId())) {
            throw new BusinessException("PARK_SCOPE_DENIED", "记录不属于当前园区");
        }
        return ApiResponse.success(detail);
    }

    public ApiResponse<VehicleAdminDetailResponse> getVehicleDetail(Long vehicleId, HttpServletRequest request) {
        return getVehicleDetail(vehicleId, null, request);
    }

    @GetMapping("/dashboard/summary")
    @Operation(summary = "看板汇总", description = "任务、车辆、订单与异常的汇总计数")
    public ApiResponse<AdminDashboardSummaryResponse> getDashboardSummary(
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(adminDashboardService.getSummary(parkId));
    }

    @GetMapping("/parks")
    @Operation(summary = "查询园区列表", description = "管理端 token 或移动下单页使用的 X-Mobile-Api-Key")
    @SecurityRequirement(name = "")
    public ApiResponse<List<ParkResponse>> listParks(HttpServletRequest request) {
        requireAdminOrMobileOrderKey(request);
        return ApiResponse.success(parkPilotService.listParks());
    }

    @GetMapping("/park/layout")
    @Operation(summary = "获取园区布局", description = "包含站点、道路与车辆位置的地图布局")
    @SecurityRequirement(name = "")
    public ApiResponse<ParkLayoutResponse> getParkLayout(@RequestParam(required = false) Long parkId,
                                                         HttpServletRequest request) {
        requireAdminOrMobileOrderKey(request);
        if (parkId == null) {
            return ApiResponse.success(parkPilotService.getLayout());
        }
        return ApiResponse.success(parkPilotService.getLayout(parkId));
    }

    @GetMapping("/park/geo/calibration-points")
    @Operation(summary = "查询地理校准点")
    public ApiResponse<List<GeoCalibrationPointResponse>> listGeoCalibrationPoints(
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(coordinateTransformService.listCalibrationPoints(parkId));
    }

    @GetMapping("/park/geo/transform")
    @Operation(summary = "地理坐标转换", description = "园区局部坐标与 GCJ-02 坐标互转")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回坐标转换结果"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "必须提供 parkX/parkY 或 longitude/latitude")
    })
    public ApiResponse<GeoTransformResponse> transformGeoCoordinates(
            @RequestParam(required = false) BigDecimal parkX,
            @RequestParam(required = false) BigDecimal parkY,
            @RequestParam(required = false) BigDecimal longitude,
            @RequestParam(required = false) BigDecimal latitude,
            HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        if (parkX != null && parkY != null) {
            return coordinateTransformService.parkToGcj02(parkX, parkY)
                    .map(ApiResponse::success)
                    .orElseGet(() -> ApiResponse.failure("GEO_TRANSFORM_DISABLED", "Geo transform is disabled"));
        }
        if (longitude != null && latitude != null) {
            return coordinateTransformService.gcj02ToPark(longitude, latitude)
                    .map(ApiResponse::success)
                    .orElseGet(() -> ApiResponse.failure("GEO_TRANSFORM_DISABLED", "Geo transform is disabled"));
        }
        return ApiResponse.failure("GEO_TRANSFORM_INVALID", "Provide parkX/parkY or longitude/latitude");
    }

    @GetMapping("/park/metadata")
    @Operation(summary = "获取园区地理元数据", description = "阶段七 7.3：返回园区锚点/尺寸/场景标识等元数据，供前端替代硬编码 ZJF_PILOT_GEO")
    @SecurityRequirement(name = "")
    public ApiResponse<java.util.Map<String, Object>> getParkMetadata(@RequestParam(required = false) Long parkId,
                                                                       HttpServletRequest request) {
        requireAdminOrMobileOrderKey(request);
        ParkEntity park;
        if (parkId != null) {
            park = parkMapper.selectById(parkId);
        } else {
            Page<ParkEntity> parkPage = parkMapper.selectPage(new Page<>(1, 1, false),
                    com.baomidou.mybatisplus.core.toolkit.Wrappers.<ParkEntity>lambdaQuery()
                            .eq(ParkEntity::getDefaultFlag, 1)
                            .eq(ParkEntity::getDeleted, 0));
            List<ParkEntity> parkRecords = parkPage.getRecords();
            park = parkRecords.isEmpty() ? null : parkRecords.get(0);
        }
        if (park == null) {
            return ApiResponse.failure("PARK_NOT_FOUND", "Park not found");
        }
        java.util.Map<String, Object> metadata = new java.util.LinkedHashMap<>();
        metadata.put("parkId", park.getId());
        metadata.put("parkCode", park.getParkCode());
        metadata.put("parkName", park.getParkName());
        metadata.put("scenarioCode", park.getScenarioCode());
        metadata.put("anchorLng", park.getAnchorLng());
        metadata.put("anchorLat", park.getAnchorLat());
        metadata.put("centerLng", park.getCenterLng());
        metadata.put("centerLat", park.getCenterLat());
        metadata.put("parkWidthPx", park.getMapWidth());
        metadata.put("parkHeightPx", park.getMapHeight());
        metadata.put("parkWidthMeters", park.getParkWidthMeters());
        metadata.put("parkHeightMeters", park.getParkHeightMeters());
        metadata.put("mapProvider", park.getMapProvider());
        return ApiResponse.success(metadata);
    }

    @GetMapping("/park/stations")
    @Operation(summary = "查询园区站点列表", description = "管理端 token 或移动下单页使用的 X-Mobile-Api-Key")
    @SecurityRequirement(name = "")
    public ApiResponse<List<ParkStationResponse>> listParkStations(@RequestParam(required = false) Long parkId,
                                                                   HttpServletRequest request) {
        requireAdminOrMobileOrderKey(request);
        if (parkId == null) {
            return ApiResponse.success(parkPilotService.listStations());
        }
        return ApiResponse.success(parkPilotService.listStations(parkId));
    }

    @GetMapping("/park/vehicles")
    @Operation(summary = "查询园区车辆快照", description = "管理端 token 或 X-Mobile-Api-Key，用于订单追踪")
    @SecurityRequirement(name = "")
    public ApiResponse<List<ParkVehicleSnapshotResponse>> listParkVehicles(
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        requireAdminOrMobileOrderKey(request);
        return ApiResponse.success(parkId == null
                ? parkPilotService.listVehicleSnapshots()
                : parkPilotService.listVehicleSnapshots(parkId));
    }

    /** Compatibility overload for internal callers that request the default/all scope. */
    public ApiResponse<List<ParkVehicleSnapshotResponse>> listParkVehicles(HttpServletRequest request) {
        requireAdminOrMobileOrderKey(request);
        return ApiResponse.success(parkPilotService.listVehicleSnapshots());
    }

    @GetMapping("/park/geofences")
    @Operation(summary = "查询园区围栏列表", description = "管理端 token 或移动下单页使用的 X-Mobile-Api-Key")
    @SecurityRequirement(name = "")
    public ApiResponse<List<ParkGeofenceResponse>> listParkGeofences(@RequestParam(required = false) Long parkId,
                                                                     HttpServletRequest request) {
        requireAdminOrMobileOrderKey(request);
        return ApiResponse.success(parkPilotService.listGeofences(parkId));
    }

    @GetMapping("/park/overview")
    @Operation(summary = "查询园区总览列表", description = "所有园区的汇总统计")
    public ApiResponse<List<ParkOverviewResponse>> listParkOverview(HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(parkPilotService.listParkOverview());
    }

    @GetMapping("/park/orders")
    @Operation(summary = "查询园区订单快照",
            description = "在限定窗口内最多返回 20 行（非终态或 24 小时内更新）；"
                    + "truncated=true 表示窗口已耗尽，因此这不是该园区的完整积压")
    @SecurityRequirement(name = "")
    public ApiResponse<ParkOrderSnapshotListResponse> listParkOrders(
        @RequestParam(required = false) Long parkId, HttpServletRequest request) {
        requireAdminOrMobileOrderKey(request);
        return ApiResponse.success(parkId == null
                ? parkPilotService.listOrderSnapshots()
                : parkPilotService.listOrderSnapshots(parkId));
    }

    public ApiResponse<ParkOrderSnapshotListResponse> listParkOrders(HttpServletRequest request) {
        return listParkOrders(null, request);
    }

    /**
     * 移动端追踪用的聚合读（路线图 §16.3）。
     *
     * <p>取代手机页原来每 1.5 s 打一次的 {@code /park/orders} + {@code /park/vehicles}：那两个是整园读
     * ——实测一次轮询搬 209 KB（35 台车各带三条折线占大头），并且订单侧是全表读后内存排序，
     * 积压上来 p95 就从 155 ms 走到 1.07 s。这里只回"这一单 + 这辆车 + 最近几单的精简行"。
     * 整园那两个接口原样留给大屏/工作台。
     */
    @GetMapping("/park/track")
    @Operation(summary = "移动下单页追踪聚合",
            description = "管理端 token 或 X-Mobile-Api-Key；返回一个订单及其车辆和精简的近期记录")
    @SecurityRequirement(name = "")
    public ApiResponse<ParkTrackResponse> getParkTrack(@RequestParam(required = false) Long parkId,
                                                       @RequestParam(required = false) Long orderId,
                                                       @RequestParam(required = false, defaultValue = "8") int recentLimit,
                                                       HttpServletRequest request) {
        requireAdminOrMobileOrderKey(request);
        return ApiResponse.success(parkPilotService.buildTrackSnapshot(parkId, orderId, recentLimit));
    }

    @PostMapping("/park/orders")
    @Operation(summary = "通过移动端 API Key 创建园区订单", description = "通过 X-Mobile-Api-Key 请求头认证（SEC-06：不再接受查询参数传递）", security = {})
    @SecurityRequirement(name = "")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "订单已创建"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "移动端 API Key 无效或参数校验失败")
    })
    public ApiResponse<ParkOrderCreateResponse> createParkOrder(@Valid @RequestBody ParkOrderCreateRequest request,
                                                                  jakarta.servlet.http.HttpServletRequest httpRequest) {
        requireAdminOrMobileOrderKey(httpRequest);
        return ApiResponse.success(parkPilotCommandService.createParkOrder(request));
    }

    private void requireAdminOrMobileOrderKey(HttpServletRequest request) {
        bindAdminTokenIfPresent(request);
        if (AdminAuthSupport.fromRequest(request) != null) {
            AdminAuthSupport.requireAuth(request);
            return;
        }
        // SEC-06 fix: mobile API key must be supplied via the X-Mobile-Api-Key header only.
        // Query-string credentials leak into access logs and referrer headers.
        String mobileKey = request.getHeader("X-Mobile-Api-Key");
        mobileOrderAuthService.validateMobileOrderKey(mobileKey);
    }

    private void ensureOrderPark(Long orderId, Long parkId) {
        if (parkId != null && !adminParkScopeService.matchesOrder(orderId, parkId)) {
            throw new BusinessException("PARK_SCOPE_DENIED", "记录不属于当前园区");
        }
    }

    private void ensureTaskPark(Long taskId, Long parkId) {
        if (parkId == null) {
            return;
        }
        DispatchTaskEntity task = dispatchTaskMapper.selectById(taskId);
        if (task == null || !adminParkScopeService.matchesOrder(task.getOrderId(), parkId)) {
            throw new BusinessException("PARK_SCOPE_DENIED", "记录不属于当前园区");
        }
    }

    private void ensureBatchTaskPark(AdminBatchTaskRequest request) {
        if (request.getParkId() != null) {
            request.getTaskIds().forEach(taskId -> ensureTaskPark(taskId, request.getParkId()));
        }
    }

    /** 拦截器可选鉴权路径未绑定时，从 X-Admin-Token 补绑（M8-R7 / 工作台带 token 访问 park API）。 */
    private void bindAdminTokenIfPresent(HttpServletRequest request) {
        if (AdminAuthSupport.fromRequest(request) != null) {
            return;
        }
        String token = request.getHeader("X-Admin-Token");
        if (token == null || token.isBlank()) {
            return;
        }
        AdminAuthContext context = adminAuthService.resolveToken(token);
        if (context == null) {
            return;
        }
        request.setAttribute(AdminAuthSupport.ADMIN_ROLE_ATTRIBUTE, context.getRole().name());
        request.setAttribute(AdminAuthSupport.ADMIN_USER_ID_ATTRIBUTE, context.getUserId());
        request.setAttribute(AdminAuthSupport.ADMIN_USERNAME_ATTRIBUTE, context.getUsername());
        request.setAttribute(AdminAuthSupport.ADMIN_DISPLAY_NAME_ATTRIBUTE, context.getDisplayName());
    }

    private OperatorIdentity resolveOperator(HttpServletRequest request) {
        AdminAuthContext context = AdminAuthSupport.fromRequest(request);
        if (context == null || context.getUsername() == null) {
            return new OperatorIdentity("system", "系统");
        }
        String name = context.getDisplayName() != null ? context.getDisplayName() : context.getUsername();
        return new OperatorIdentity(context.getUsername(), name);
    }

    private record OperatorIdentity(String id, String name) {
    }
}
