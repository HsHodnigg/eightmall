package com.eightmall.modules.customdemand.controller;

import com.eightmall.common.annotation.AdminAuthRequired;
import com.eightmall.common.model.PageResponse;
import com.eightmall.modules.customdemand.dto.CustomDemandResponse;
import com.eightmall.modules.customdemand.dto.CustomDemandStatusUpdateRequest;
import com.eightmall.modules.customdemand.dto.FollowRecordRequest;
import com.eightmall.modules.customdemand.service.CustomDemandService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台定制需求单控制器。
 */
@Validated
@RestController
@RequestMapping("/api/admin/custom-demands")
@AdminAuthRequired
public class AdminCustomDemandController {

    private final CustomDemandService customDemandService;

    public AdminCustomDemandController(CustomDemandService customDemandService) {
        this.customDemandService = customDemandService;
    }

    /**
     * 查询需求单列表。
     */
    @GetMapping
    public PageResponse<CustomDemandResponse> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return customDemandService.listForAdmin(status, keyword, page, pageSize);
    }

    /**
     * 查询需求单详情。
     */
    @GetMapping("/{id}")
    public CustomDemandResponse detail(@PathVariable Long id) {
        return customDemandService.detailForAdmin(id);
    }

    /**
     * 更新需求单状态。
     */
    @PatchMapping("/{id}/status")
    public CustomDemandResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody CustomDemandStatusUpdateRequest request
    ) {
        return customDemandService.updateStatus(id, request);
    }

    /**
     * 添加跟进记录。
     */
    @PostMapping("/{id}/follow-record")
    public CustomDemandResponse addFollowRecord(
            @PathVariable Long id,
            @Valid @RequestBody FollowRecordRequest request
    ) {
        return customDemandService.addFollowRecord(id, request);
    }
}
