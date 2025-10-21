package com.cjk.service;

import com.cjk.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 用户服务接口 - 定义用户相关的业务方法
 * 
 * 服务层设计原则：
 * 1. 业务逻辑封装：将复杂的业务规则封装在服务层
 * 2. 事务管理：确保数据一致性
 * 3. 缓存策略：提高查询性能
 * 4. 异常处理：统一处理业务异常
 * 
 * MyBatis Plus 服务接口：
 * - IService<T>：MyBatis Plus提供的通用服务接口
 * - 包含基础的CRUD操作方法
 * - 支持分页查询、条件查询等高级功能
 * 
 * 业务方法设计：
 * - 用户认证：登录验证、密码校验
 * - 用户管理：增删改查、状态管理
 * - 权限控制：角色验证、权限检查
 * - 数据统计：用户统计、活跃度分析
 * 
 * 扩展方法：
 * 除了继承IService的基础方法外，还可以定义业务特定的方法
 * 例如：用户登录、权限验证、密码重置等
 * 
 * @author 智能学习平台开发团队
 * @version 1.0
 * @since 2024-01-01
 */
public interface UserService extends IService<User> {
    
    // TODO: 添加业务特定的方法
    // 例如：
    // User login(String username, String password);
    // boolean checkAdminPermission(Long userId);
    // void resetPassword(Long userId, String newPassword);
    // List<User> getActiveUsers();
    // UserStatistics getUserStatistics();

} 