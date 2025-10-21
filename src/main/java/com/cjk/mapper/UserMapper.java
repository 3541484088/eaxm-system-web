package com.cjk.mapper;

import com.cjk.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 用户数据访问层接口 - 用户表的数据操作
 * 
 * 功能说明：
 * 1. 继承MyBatis Plus的BaseMapper，获得基础CRUD操作
 * 2. 提供用户相关的数据库操作方法
 * 3. 支持复杂查询和自定义SQL
 * 4. 处理用户数据的增删改查
 * 
 * MyBatis Plus BaseMapper 提供的方法：
 * - insert(T entity)：插入单条记录
 * - deleteById(Serializable id)：根据主键删除
 * - updateById(T entity)：根据主键更新
 * - selectById(Serializable id)：根据主键查询
 * - selectList(Wrapper<T> queryWrapper)：条件查询列表
 * - selectPage(IPage<T> page, Wrapper<T> queryWrapper)：分页查询
 * 
 * 数据库表：users
 * 主键：id（自增）
 * 索引：username（唯一索引）
 * 
 * 扩展方法：
 * 可以在此接口中添加自定义的查询方法，例如：
 * - 根据用户名查询用户
 * - 根据角色查询用户列表
 * - 用户统计相关查询
 * 
 * @author 智能学习平台开发团队
 * @version 1.0
 * @since 2024-01-01
 */
public interface UserMapper extends BaseMapper<User> {
    
    // TODO: 添加自定义查询方法
    // 例如：
    // User selectByUsername(String username);
    // List<User> selectByRole(String role);
    // List<User> selectActiveUsers();
    // UserStatistics selectUserStatistics();
    
} 