package com.eightmall.common.config;

import com.eightmall.common.model.ApiResponse;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

@ControllerAdvice
/**
 * 全局响应包装器。
 *
 * 让控制器可以直接返回业务对象，最终统一包装为 ApiResponse。
 */
public class GlobalResponseAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(
            Object body,
            MethodParameter returnType,
            MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request,
            ServerHttpResponse response
    ) {
        if (body instanceof ApiResponse<?>) {
            return body;
        }
        if (response instanceof ServletServerHttpResponse servletResponse) {
            String contentType = servletResponse.getServletResponse().getContentType();
            if (contentType != null && contentType.contains(MediaType.TEXT_EVENT_STREAM_VALUE)) {
                return body;
            }
        }
        return ApiResponse.success(body);
    }
}
