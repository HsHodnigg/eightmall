package com.eightmall.modules.customdemand.controller;

import com.eightmall.common.annotation.AppAuthRequired;
import com.eightmall.common.exception.UnauthorizedException;
import com.eightmall.common.model.PageResponse;
import com.eightmall.common.security.AuthContext;
import com.eightmall.common.security.AuthUser;
import com.eightmall.modules.customdemand.dto.CustomDemandCreateRequest;
import com.eightmall.modules.customdemand.dto.CustomDemandResponse;
import com.eightmall.modules.customdemand.service.CustomDemandService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端定制需求单控制器。
 */
@Validated
@RestController
@RequestMapping("/api/app/custom-demands")
@AppAuthRequired
public class AppCustomDemandController {

    private final CustomDemandService customDemandService;

    public AppCustomDemandController(CustomDemandService customDemandService) {
        this.customDemandService = customDemandService;
    }

    /**
     * 提交定制需求单。
     */
    @PostMapping
    public CustomDemandResponse create(@Valid @RequestBody CustomDemandCreateRequest request) {
        return customDemandService.create(requireUserId(), request);
    }

    /**
     * 查询我的需求单列表。
     */
    @GetMapping
    public PageResponse<CustomDemandResponse> list(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return customDemandService.listForApp(requireUserId(), status, page, pageSize);
    }

    /**
     * 查询需求单详情。
     */
    @GetMapping("/{id}")
    public CustomDemandResponse detail(@PathVariable Long id) {
        return customDemandService.detailForApp(requireUserId(), id);
    }

    private Long requireUserId() {
        AuthUser authUser = AuthContext.get();
        if (authUser == null) {
            throw new UnauthorizedException("未登录");
        }
        return authUser.getId();
    }
}
