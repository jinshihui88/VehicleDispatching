package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAuthContext;
import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.dto.AdminFieldOpsAssignRequest;
import com.fsd.admin.dto.AdminFieldOpsStatusUpdateRequest;
import com.fsd.admin.service.FieldOpsTicketAdminService;
import com.fsd.admin.vo.AdminFieldOpsTicketResponse;
import com.fsd.common.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/field-ops")
@Tag(name = "现场运维", description = "现场工单与异常指派")
@SecurityRequirement(name = "adminToken")
public class AdminFieldOpsController {

    private final FieldOpsTicketAdminService fieldOpsTicketAdminService;

    public AdminFieldOpsController(FieldOpsTicketAdminService fieldOpsTicketAdminService) {
        this.fieldOpsTicketAdminService = fieldOpsTicketAdminService;
    }

    @PostMapping("/exceptions/{exceptionId}/assign")
    @Operation(summary = "将异常指派给现场运维", description = "根据调度异常创建现场运维工单")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "工单已创建"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "参数校验失败"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "需要管理员角色")
    })
    public ApiResponse<AdminFieldOpsTicketResponse> assign(@PathVariable Long exceptionId,
                                                           @Valid @RequestBody AdminFieldOpsAssignRequest body,
                                                           @RequestParam(required = false) Long parkId,
                                                           HttpServletRequest request) {
        AdminAuthContext auth = AdminAuthSupport.requireAuth(request);
        AdminAuthSupport.requireAdmin(request);
        return ApiResponse.success(fieldOpsTicketAdminService.assignFromException(
                exceptionId, body.getAssigneeUserId(), body.getNotes(), auth.getUsername(), parkId));
    }

    public ApiResponse<AdminFieldOpsTicketResponse> assign(@PathVariable Long exceptionId,
                                                           @Valid @RequestBody AdminFieldOpsAssignRequest body,
                                                           HttpServletRequest request) {
        return assign(exceptionId, body, null, request);
    }

    @GetMapping("/tickets")
    @Operation(summary = "查询现场运维工单列表", description = "按处理人或状态过滤")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "已返回工单列表"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<List<AdminFieldOpsTicketResponse>> list(@RequestParam(required = false) Long assigneeUserId,
                                                               @RequestParam(required = false) String status,
                                                               @RequestParam(required = false) Long parkId,
                                                               HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(parkId == null
                ? fieldOpsTicketAdminService.listTickets(assigneeUserId, status)
                : fieldOpsTicketAdminService.listTickets(assigneeUserId, status, parkId));
    }

    public ApiResponse<List<AdminFieldOpsTicketResponse>> list(@RequestParam(required = false) Long assigneeUserId,
                                                               @RequestParam(required = false) String status,
                                                               HttpServletRequest request) {
        return list(assigneeUserId, status, null, request);
    }

    @PutMapping("/tickets/{ticketId}/status")
    @Operation(summary = "更新工单状态", description = "将现场运维工单流转到新状态")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "状态已更新"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "状态值无效"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "未认证")
    })
    public ApiResponse<AdminFieldOpsTicketResponse> updateStatus(@PathVariable Long ticketId,
                                                                 @Valid @RequestBody AdminFieldOpsStatusUpdateRequest body,
                                                                 @RequestParam(required = false) Long parkId,
                                                                 HttpServletRequest request) {
        AdminAuthSupport.requireAuth(request);
        return ApiResponse.success(parkId == null
                ? fieldOpsTicketAdminService.updateStatus(ticketId, body.getStatus(), body.getNotes())
                : fieldOpsTicketAdminService.updateStatus(ticketId, body.getStatus(), body.getNotes(), parkId));
    }

    public ApiResponse<AdminFieldOpsTicketResponse> updateStatus(@PathVariable Long ticketId,
                                                                 @Valid @RequestBody AdminFieldOpsStatusUpdateRequest body,
                                                                 HttpServletRequest request) {
        return updateStatus(ticketId, body, null, request);
    }
}
