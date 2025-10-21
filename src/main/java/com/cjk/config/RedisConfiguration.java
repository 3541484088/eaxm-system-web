package com.cjk.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis配置类 - 配置Redis连接和序列化方式
 * 
 * 功能说明：
 * 1. 配置RedisTemplate Bean，用于Redis数据操作
 * 2. 设置键和值的序列化方式
 * 3. 支持Hash结构的序列化配置
 * 4. 提供统一的Redis操作接口
 * 
 * 序列化策略：
 * - Key序列化：使用StringRedisSerializer，键以字符串形式存储
 * - Value序列化：使用GenericJackson2JsonRedisSerializer，值以JSON格式存储
 * - Hash序列化：键值都使用相同的序列化策略
 * 
 * 序列化器选择原因：
 * 1. StringRedisSerializer：
 *    - 键以字符串形式存储，便于查看和调试
 *    - 支持通配符查询（keys pattern）
 *    - 内存占用较小
 * 
 * 2. GenericJackson2JsonRedisSerializer：
 *    - 值以JSON格式存储，支持复杂对象
 *    - 自动处理类型信息，反序列化时能恢复原始类型
 *    - 兼容性好，支持各种Java对象
 * 
 * Redis使用场景：
 * - 用户会话管理
 * - 数据缓存加速
 * - 分布式锁
 * - 排行榜功能
 * - 消息队列
 * 
 * @author 智能学习平台开发团队
 * @version 1.0
 * @since 2024-01-01
 */
@Configuration  // Spring配置类注解，标识这是一个配置类
public class RedisConfiguration {
    
    /**
     * 配置RedisTemplate Bean
     * 
     * RedisTemplate是Spring Data Redis提供的核心类：
     * - 封装了Redis的常用操作
     * - 支持多种数据类型（String、Hash、List、Set、ZSet）
     * - 提供事务支持
     * - 自动处理连接管理
     * 
     * 泛型说明：
     * - String：键的类型，统一使用字符串
     * - Object：值的类型，支持任意Java对象
     * 
     * @param connectionFactory Redis连接工厂，由Spring自动注入
     * @return 配置好的RedisTemplate实例
     */
    @Bean  // Spring Bean注解，注册为Spring容器中的Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        // 创建RedisTemplate实例
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        // 设置连接工厂
        template.setConnectionFactory(connectionFactory);

        // 设置普通键的序列化方式（String类型）
        template.setKeySerializer(new StringRedisSerializer());
        // 设置普通值的序列化方式（JSON格式）
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());

        // 设置Hash键的序列化方式（String类型）
        template.setHashKeySerializer(new StringRedisSerializer());
        // 设置Hash值的序列化方式（JSON格式）
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());

        // 初始化模板，应用所有配置
        template.afterPropertiesSet();
        return template;
    }
}
