package com.eightmall;

import com.eightmall.common.config.EightMallAdminProperties;
import com.eightmall.common.config.EightMallAuthProperties;
import com.eightmall.common.config.EightMallUploadProperties;
import com.eightmall.common.config.EightMallWechatProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableConfigurationProperties({
        EightMallAuthProperties.class,
        EightMallUploadProperties.class,
        EightMallAdminProperties.class,
        EightMallWechatProperties.class
})
@MapperScan("com.eightmall.modules.*.mapper")
@SpringBootApplication
/**
 * 服务端启动入口。
 */
public class EightMallApplication {

    public static void main(String[] args) {
        SpringApplication.run(EightMallApplication.class, args);
    }
}
