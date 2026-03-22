package com.eightmall.modules.user.service;

import com.eightmall.common.config.EightMallWechatProperties;
import com.eightmall.common.exception.BusinessException;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * 微信认证客户端。
 *
 * 负责调用微信 code2session 接口获取用户 openId。
 * 支持 mock 模式方便本地开发。
 */
@Component
public class WechatAuthClient {

    private static final Logger log = LoggerFactory.getLogger(WechatAuthClient.class);

    private static final String CODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session"
            + "?appid={appId}&secret={secret}&js_code={code}&grant_type=authorization_code";

    private final EightMallWechatProperties wechatProperties;
    private final RestTemplate restTemplate;

    public WechatAuthClient(EightMallWechatProperties wechatProperties, RestTemplate restTemplate) {
        this.wechatProperties = wechatProperties;
        this.restTemplate = restTemplate;
    }

    /**
     * 调用微信 code2session 接口获取会话信息。
     *
     * @param code 小程序 wx.login() 获取的 code
     * @return 微信会话响应
     */
    public WechatSessionResponse code2session(String code) {
        if (wechatProperties.isMockEnabled()) {
            log.info("wechat mock mode enabled, returning mock openId for code: {}", code);
            WechatSessionResponse mockResponse = new WechatSessionResponse();
            mockResponse.setOpenid("mock_" + code.trim());
            mockResponse.setSessionKey("mock_session_key");
            return mockResponse;
        }

        if (wechatProperties.getAppId() == null || wechatProperties.getAppId().isBlank()
                || wechatProperties.getAppSecret() == null || wechatProperties.getAppSecret().isBlank()) {
            log.error("wechat login misconfigured: appId/appSecret is empty while mock mode is disabled");
            throw new BusinessException(500, "微信登录失败：微信配置不完整");
        }

        log.info("calling wechat code2session api with code: {}", code);
        try {
            WechatSessionResponse response = restTemplate.getForObject(
                    CODE2SESSION_URL,
                    WechatSessionResponse.class,
                    wechatProperties.getAppId(),
                    wechatProperties.getAppSecret(),
                    code
            );

            if (response == null) {
                log.error("wechat code2session returned null response");
                throw new BusinessException(500, "微信登录失败：服务响应异常");
            }

            if (response.getErrcode() != null && response.getErrcode() != 0) {
                log.error("wechat code2session error: errcode={}, errmsg={}",
                        response.getErrcode(), response.getErrmsg());
                throw new BusinessException(401, "微信登录失败：" + response.getErrmsg());
            }

            if (response.getOpenid() == null || response.getOpenid().isBlank()) {
                log.error("wechat code2session returned empty openid");
                throw new BusinessException(401, "微信登录失败：获取用户信息失败");
            }

            log.info("wechat code2session success, openid: {}", response.getOpenid());
            return response;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("wechat code2session request failed", e);
            throw new BusinessException(500, "微信登录失败：网络请求异常");
        }
    }

    /**
     * 微信 code2session 接口响应。
     */
    public static class WechatSessionResponse {

        private String openid;

        @JsonProperty("session_key")
        private String sessionKey;

        private String unionid;

        private Integer errcode;

        private String errmsg;

        public String getOpenid() {
            return openid;
        }

        public void setOpenid(String openid) {
            this.openid = openid;
        }

        public String getSessionKey() {
            return sessionKey;
        }

        public void setSessionKey(String sessionKey) {
            this.sessionKey = sessionKey;
        }

        public String getUnionid() {
            return unionid;
        }

        public void setUnionid(String unionid) {
            this.unionid = unionid;
        }

        public Integer getErrcode() {
            return errcode;
        }

        public void setErrcode(Integer errcode) {
            this.errcode = errcode;
        }

        public String getErrmsg() {
            return errmsg;
        }

        public void setErrmsg(String errmsg) {
            this.errmsg = errmsg;
        }
    }
}
