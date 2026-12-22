package com.fsd.admin.controller;

import com.fsd.admin.auth.AdminAction;
import com.fsd.admin.auth.AdminAuthSupport;
import com.fsd.admin.auth.AdminPermissionService;
import com.fsd.admin.auth.AdminResource;
import com.fsd.admin.dto.AdminGeofenceUpdateRequest;
import com.fsd.admin.dto.AdminGeofenceUpsertRequest;
import com.fsd.admin.dto.AdminBatterySwapCabinetUpsertRequest;
import com.fsd.admin.dto.AdminChargingPileUpsertRequest;
import com.fsd.admin.dto.AdminParkUpsertRequest;
import com.fsd.admin.dto.AdminParkingSlotUpsertRequest;
import com.fsd.admin.dto.AdminRoadNodeUpsertRequest;
import com.fsd.admin.dto.AdminRoadSegmentUpsertRequest;
import com.fsd.admin.dto.AdminStationUpsertRequest;
import com.fsd.admin.service.InfrastructureAdminService;
import com.fsd.admin.vo.AdminGeofenceResponse;
import com.fsd.admin.vo.AdminBatterySwapCabinetResponse;
import com.fsd.admin.vo.AdminChargingPileResponse;
import com.fsd.admin.vo.AdminParkResponse;
import com.fsd.admin.vo.AdminParkingSlotResponse;
import com.fsd.admin.vo.AdminRoadNodeResponse;
import com.fsd.admin.vo.AdminRoadSegmentResponse;
import com.fsd.admin.vo.AdminStationResponse;
import com.fsd.common.model.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/admin/infrastructure")
@Tag(name = "园区基础设施", description = "园区、站点、路网、车位、充电桩与换电柜")
@SecurityRequirement(name = "adminToken")
public class AdminInfrastructureController {

    private final InfrastructureAdminService infrastructureAdminService;
    private final AdminPermissionService adminPermissionService;

    public AdminInfrastructureController(InfrastructureAdminService infrastructureAdminService,
                                        AdminPermissionService adminPermissionService) {
        this.infrastructureAdminService = infrastructureAdminService;
        this.adminPermissionService = adminPermissionService;
    }

    @GetMapping("/parks")
    @Operation(summary = "查询园区列表")
    public ApiResponse<List<AdminParkResponse>> listParks(HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.listParks());
    }

    @PostMapping("/parks")
    @Operation(summary = "创建园区")
    public ApiResponse<AdminParkResponse> createPark(@Valid @RequestBody AdminParkUpsertRequest body,
                                                     HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.createPark(body));
    }

    @PutMapping("/parks/{parkId}")
    @Operation(summary = "更新园区")
    public ApiResponse<AdminParkResponse> updatePark(@PathVariable Long parkId,
                                                     @Valid @RequestBody AdminParkUpsertRequest body,
                                                     HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.updatePark(parkId, body));
    }

    @PostMapping("/parks/{parkId}/toggle-status")
    @Operation(summary = "切换园区启用状态")
    public ApiResponse<AdminParkResponse> toggleParkStatus(@PathVariable Long parkId,
                                                           HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.toggleParkStatus(parkId));
    }

    @GetMapping("/stations")
    @Operation(summary = "查询站点列表")
    public ApiResponse<List<AdminStationResponse>> listStations(@RequestParam(required = false) Long parkId,
                                                                HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.listStations(parkId));
    }

    @PostMapping("/stations")
    @Operation(summary = "创建站点")
    public ApiResponse<AdminStationResponse> createStation(@Valid @RequestBody AdminStationUpsertRequest body,
                                                           HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.createStation(body));
    }

    @PutMapping("/stations/{stationId}")
    @Operation(summary = "更新站点")
    public ApiResponse<AdminStationResponse> updateStation(@PathVariable Long stationId,
                                                           @Valid @RequestBody AdminStationUpsertRequest body,
                                                           HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.updateStation(stationId, body));
    }

    @GetMapping("/parking-slots")
    @Operation(summary = "查询车位列表")
    public ApiResponse<List<AdminParkingSlotResponse>> listParkingSlots(@RequestParam(required = false) Long parkId,
                                                                        HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.listParkingSlots(parkId));
    }

    @PostMapping("/parking-slots")
    @Operation(summary = "创建车位")
    public ApiResponse<AdminParkingSlotResponse> createParkingSlot(@Valid @RequestBody AdminParkingSlotUpsertRequest body,
                                                                   HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.createParkingSlot(body));
    }

    @PutMapping("/parking-slots/{slotId}")
    @Operation(summary = "更新车位")
    public ApiResponse<AdminParkingSlotResponse> updateParkingSlot(@PathVariable Long slotId,
                                                                   @Valid @RequestBody AdminParkingSlotUpsertRequest body,
                                                                   HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.updateParkingSlot(slotId, body));
    }

    @GetMapping("/charging-piles")
    @Operation(summary = "查询充电桩列表")
    public ApiResponse<List<AdminChargingPileResponse>> listChargingPiles(@RequestParam(required = false) Long parkId,
                                                                          HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.listChargingPiles(parkId));
    }

    @PostMapping("/charging-piles")
    @Operation(summary = "创建充电桩")
    public ApiResponse<AdminChargingPileResponse> createChargingPile(@Valid @RequestBody AdminChargingPileUpsertRequest body,
                                                                       HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.createChargingPile(body));
    }

    @PutMapping("/charging-piles/{pileId}")
    @Operation(summary = "更新充电桩")
    public ApiResponse<AdminChargingPileResponse> updateChargingPile(@PathVariable Long pileId,
                                                                     @Valid @RequestBody AdminChargingPileUpsertRequest body,
                                                                     HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.updateChargingPile(pileId, body));
    }

    @GetMapping("/swap-cabinets")
    @Operation(summary = "查询换电柜列表")
    public ApiResponse<List<AdminBatterySwapCabinetResponse>> listSwapCabinets(
            @RequestParam(required = false) Long parkId,
            HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.listBatterySwapCabinets(parkId));
    }

    @PostMapping("/swap-cabinets")
    @Operation(summary = "创建换电柜")
    public ApiResponse<AdminBatterySwapCabinetResponse> createSwapCabinet(
            @Valid @RequestBody AdminBatterySwapCabinetUpsertRequest body,
            HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.createBatterySwapCabinet(body));
    }

    @PutMapping("/swap-cabinets/{cabinetId}")
    @Operation(summary = "更新换电柜")
    public ApiResponse<AdminBatterySwapCabinetResponse> updateSwapCabinet(
            @PathVariable Long cabinetId,
            @Valid @RequestBody AdminBatterySwapCabinetUpsertRequest body,
            HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.updateBatterySwapCabinet(cabinetId, body));
    }

    @PostMapping("/swap-cabinets/{cabinetId}/delete")
    @Operation(summary = "删除换电柜")
    public ApiResponse<Void> deleteSwapCabinet(@PathVariable Long cabinetId, HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        infrastructureAdminService.deleteBatterySwapCabinet(cabinetId);
        return ApiResponse.success(null);
    }

    @GetMapping("/road-nodes")
    @Operation(summary = "查询路网节点列表")
    public ApiResponse<List<AdminRoadNodeResponse>> listRoadNodes(@RequestParam(required = false) Long parkId,
                                                                  HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.listRoadNodes(parkId));
    }

    @PostMapping("/road-nodes")
    @Operation(summary = "创建路网节点")
    public ApiResponse<AdminRoadNodeResponse> createRoadNode(@Valid @RequestBody AdminRoadNodeUpsertRequest body,
                                                             HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.createRoadNode(body));
    }

    @PutMapping("/road-nodes/{nodeId}")
    @Operation(summary = "更新路网节点")
    public ApiResponse<AdminRoadNodeResponse> updateRoadNode(@PathVariable Long nodeId,
                                                             @Valid @RequestBody AdminRoadNodeUpsertRequest body,
                                                             HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.updateRoadNode(nodeId, body));
    }

    @GetMapping("/road-segments")
    @Operation(summary = "查询路段列表")
    public ApiResponse<List<AdminRoadSegmentResponse>> listRoadSegments(@RequestParam(required = false) Long parkId,
                                                                        HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.listRoadSegments(parkId));
    }

    @PostMapping("/road-segments")
    @Operation(summary = "创建路段")
    public ApiResponse<AdminRoadSegmentResponse> createRoadSegment(@Valid @RequestBody AdminRoadSegmentUpsertRequest body,
                                                                   HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.createRoadSegment(body));
    }

    @PutMapping("/road-segments/{segmentId}")
    @Operation(summary = "更新路段")
    public ApiResponse<AdminRoadSegmentResponse> updateRoadSegment(@PathVariable Long segmentId,
                                                                   @Valid @RequestBody AdminRoadSegmentUpsertRequest body,
                                                                   HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.updateRoadSegment(segmentId, body));
    }

    @PostMapping("/road-segments/{segmentId}/toggle-status")
    @Operation(summary = "切换路段状态")
    public ApiResponse<AdminRoadSegmentResponse> toggleRoadSegmentStatus(@PathVariable Long segmentId,
                                                                         HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.toggleRoadSegmentStatus(segmentId));
    }

    @GetMapping("/geofences")
    @Operation(summary = "查询地理围栏列表")
    public ApiResponse<List<AdminGeofenceResponse>> listGeofences(@RequestParam Long parkId,
                                                                  HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.listGeofences(parkId));
    }

    @PostMapping("/geofences")
    @Operation(summary = "创建地理围栏")
    public ApiResponse<AdminGeofenceResponse> createGeofence(@Valid @RequestBody AdminGeofenceUpsertRequest body,
                                                             HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.createGeofence(body));
    }

    @PutMapping("/geofences/{geofenceId}")
    @Operation(summary = "更新地理围栏")
    public ApiResponse<AdminGeofenceResponse> updateGeofence(@PathVariable Long geofenceId,
                                                             @Valid @RequestBody AdminGeofenceUpdateRequest body,
                                                             HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        return ApiResponse.success(infrastructureAdminService.updateGeofence(geofenceId, body));
    }

    @PostMapping("/geofences/{geofenceId}/delete")
    @Operation(summary = "删除地理围栏")
    public ApiResponse<Void> deleteGeofence(@PathVariable Long geofenceId, HttpServletRequest request) {
        adminPermissionService.check(request, AdminResource.INFRASTRUCTURE, AdminAction.WRITE);
        infrastructureAdminService.deleteGeofence(geofenceId);
        return ApiResponse.success(null);
    }
}
