package com.cjk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 应用程序启动类
 * 
 * 这是整个考试系统的入口点，负责启动Spring Boot应用程序
 * 
 * @SpringBootApplication 注解说明：
 * 1. @EnableAutoConfiguration：启用Spring Boot的自动配置机制
 * 2. @ComponentScan：自动扫描当前包及子包下的所有组件
 * 3. @Configuration：标识这是一个配置类
 * 
 * Spring Boot 自动配置原理：
 * - 根据classpath中的依赖自动配置Bean
 * - 例如：检测到spring-boot-starter-web依赖，自动配置Web相关Bean
 * - 检测到mybatis-plus依赖，自动配置MyBatis Plus相关Bean
 * 
 * 启动流程：
 * 1. 加载application.yml配置文件
 * 2. 扫描并注册所有Spring组件（@Component、@Service、@Controller等）
 * 3. 初始化数据库连接池
 * 4. 启动内嵌Tomcat服务器
 * 5. 注册所有REST API端点
 * 
 * @author 智能学习平台开发团队
 * @version 1.0
 * @since 2024-01-01
 */
@SpringBootApplication  // Spring Boot核心注解，启用自动配置和组件扫描
public class WebApplication {
    
    /**
     * 应用程序主入口方法
     * 
     * JVM启动时会调用此方法，Spring Boot通过此方法启动整个应用
     * 
     * 参数说明：
     * - args：命令行参数，可通过java -jar app.jar --server.port=8080传递
     * 
     * SpringApplication.run() 方法作用：
     * 1. 创建Spring应用上下文（ApplicationContext）
     * 2. 注册所有配置类和组件
     * 3. 启动内嵌Web服务器（默认Tomcat）
     * 4. 返回ConfigurableApplicationContext实例
     * 
     * 启动成功标志：
     * - 控制台输出"启动成功"表示应用已就绪
     * - 可以通过http://localhost:8080访问应用
     * - Swagger文档地址：http://localhost:8080/doc.html
     * 
     * @param args 命令行参数数组
     */
    public static void main(String[] args) {
        // 启动Spring Boot应用程序
        SpringApplication.run(WebApplication.class, args);
        // 输出启动成功信息，便于运维人员确认应用状态
        System.out.println("启动成功");
    }
}
