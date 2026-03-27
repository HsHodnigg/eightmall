package com.eightmall.modules.appointment.controller;

import com.eightmall.common.annotation.AdminAuthRequired;
import com.eightmall.common.model.PageResponse;
import com.eightmall.modules.appointment.dto.MeasureAppointmentCreateRequest;
import com.eightmall.modules.appointment.dto.MeasureAppointmentResponse;
import com.eightmall.modules.appointment.dto.MeasureAppointmentStatusUpdateRequest;
import com.eightmall.modules.appointment.dto.MeasureAppointmentUpdateRequest;
import com.eightmall.modules.appointment.service.MeasureAppointmentService;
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
 * 后台量尺预约控制器。
 */
@Validated
@RestController
@RequestMapping("/api/admin/measure-appointments")
@AdminAuthRequired
public class AdminMeasureAppointmentController {

    private final MeasureAppointmentService measureAppointmentService;

    public AdminMeasureAppointmentController(MeasureAppointmentService measureAppointmentService) {
        this.measureAppointmentService = measureAppointmentService;
    }

    /**
     * 查询预约列表。
     */
    @GetMapping
    public PageResponse<MeasureAppointmentResponse> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long demandId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return measureAppointmentService.listForAdmin(status, demandId, keyword, page, pageSize);
    }

    /**
     * 查询预约详情。
     */
    @GetMapping("/{id}")
    public MeasureAppointmentResponse detail(@PathVariable Long id) {
        return measureAppointmentService.getDetail(id);
    }

    /**
     * 商家创建预约。
     */
    @PostMapping
    public MeasureAppointmentResponse create(@Valid @RequestBody MeasureAppointmentCreateRequest request) {
        return measureAppointmentService.createForAdmin(request);
    }

    /**
     * 修改预约信息。
     */
    @PatchMapping("/{id}")
    public MeasureAppointmentResponse update(
            @PathVariable Long id,
            @Valid @RequestBody MeasureAppointmentUpdateRequest request
    ) {
        return measureAppointmentService.update(id, request);
    }

    /**
     * 修改预约状态。
     */
    @PatchMapping("/{id}/status")
    public MeasureAppointmentResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody MeasureAppointmentStatusUpdateRequest request
    ) {
        return measureAppointmentService.updateStatus(id, request);
    }
}
