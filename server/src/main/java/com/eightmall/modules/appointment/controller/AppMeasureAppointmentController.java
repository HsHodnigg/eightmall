package com.eightmall.modules.appointment.controller;

import com.eightmall.common.annotation.AppAuthRequired;
import com.eightmall.common.exception.UnauthorizedException;
import com.eightmall.common.model.PageResponse;
import com.eightmall.common.security.AuthContext;
import com.eightmall.common.security.AuthUser;
import com.eightmall.modules.appointment.dto.AppMeasureAppointmentUpdateRequest;
import com.eightmall.modules.appointment.dto.MeasureAppointmentCreateRequest;
import com.eightmall.modules.appointment.dto.MeasureAppointmentResponse;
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
 * 用户端量尺预约控制器。
 */
@Validated
@RestController
@RequestMapping("/api/app/measure-appointments")
@AppAuthRequired
public class AppMeasureAppointmentController {

    private final MeasureAppointmentService measureAppointmentService;

    public AppMeasureAppointmentController(MeasureAppointmentService measureAppointmentService) {
        this.measureAppointmentService = measureAppointmentService;
    }

    /**
     * 创建量尺预约。
     */
    @PostMapping
    public MeasureAppointmentResponse create(@Valid @RequestBody MeasureAppointmentCreateRequest request) {
        return measureAppointmentService.createForApp(request, requireUserId());
    }

    /**
     * 查询我的预约列表。
     */
    @GetMapping
    public PageResponse<MeasureAppointmentResponse> list(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return measureAppointmentService.listForApp(requireUserId(), status, page, pageSize);
    }

    /**
     * 查询预约详情。
     */
    @GetMapping("/{id}")
    public MeasureAppointmentResponse detail(@PathVariable Long id) {
        return measureAppointmentService.getDetailForUser(requireUserId(), id);
    }

    /**
     * 用户端修改预约信息。
     * 仅允许修改自己的预约，且状态必须为 pending 或 confirmed。
     * 可修改字段：scheduledDate、timeSlot、customerRemark
     */
    @PatchMapping("/{id}")
    public MeasureAppointmentResponse update(
            @PathVariable Long id,
            @Valid @RequestBody AppMeasureAppointmentUpdateRequest request
    ) {
        return measureAppointmentService.updateForApp(requireUserId(), id, request);
    }

    private Long requireUserId() {
        AuthUser authUser = AuthContext.get();
        if (authUser == null) {
            throw new UnauthorizedException("未登录");
        }
        return authUser.getId();
    }
}
