package com.eightmall.modules.system.controller;

import com.eightmall.common.model.ApiResponse;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
/**
 * 系统健康检查控制器。
 *
 * 用于本地启动、联调和部署存活检测。
 */
public class PingController {

    @GetMapping("/ping")
    /**
     * 返回简单的 pong 响应，用于验证服务可用性。
     */
    public ApiResponse<Map<String, String>> ping() {
        return ApiResponse.success(Map.of("ping", "pong"));
    }
}
