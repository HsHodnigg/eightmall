package com.eightmall;

import com.eightmall.common.config.EightMallAdminProperties;
import com.eightmall.common.config.EightMallAuthProperties;
import com.eightmall.common.config.EightMallUploadProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableConfigurationProperties({
        EightMallAuthProperties.class,
        EightMallUploadProperties.class,
        EightMallAdminProperties.class
})
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
/**
 * 服务端启动入口。
 *
 * 当前阶段先禁用数据库自动装配，让 T04/T05 的基础框架能力可以先独立运行。
 */
public class EightMallApplication {

    public static void main(String[] args) {
        SpringApplication.run(EightMallApplication.class, args);
    }
}
