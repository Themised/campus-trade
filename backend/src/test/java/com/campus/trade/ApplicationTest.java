package com.campus.trade;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 应用启动测试
 * 验证Spring Boot应用能够正常启动
 */
@SpringBootTest
public class ApplicationTest {

    /**
     * 测试应用上下文加载
     * 预期结果：应用能够成功启动，所有Bean正常加载
     */
    @Test
    public void contextLoads() {
        // 如果应用上下文加载失败，此测试会失败
        // 这是一个基础的冒烟测试
    }
}
