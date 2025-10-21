package com.cjk.mapper;

import com.cjk.entity.Exam;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 试卷数据访问层接口 - 试卷表的数据操作
 * 
 * 功能说明：
 * 1. 继承MyBatis Plus的BaseMapper，获得基础CRUD操作
 * 2. 提供试卷相关的数据库操作方法
 * 3. 支持复杂查询和自定义SQL
 * 4. 处理试卷数据的增删改查
 * 
 * MyBatis Plus BaseMapper 提供的方法：
 * - insert(T entity)：插入单条记录
 * - deleteById(Serializable id)：根据主键删除
 * - updateById(T entity)：根据主键更新
 * - selectById(Serializable id)：根据主键查询
 * - selectList(Wrapper<T> queryWrapper)：条件查询列表
 * - selectPage(IPage<T> page, Wrapper<T> queryWrapper)：分页查询
 * 
 * 数据库表：exams
 * 主键：id（自增）
 * 索引：name（试卷名称）、status（状态）
 * 
 * 业务查询需求：
 * - 根据状态查询试卷列表
 * - 根据创建时间范围查询
 * - 试卷统计信息查询
 * - 关联题目数量查询
 * 
 * @Mapper注解说明：
 * - 标识这是一个MyBatis Mapper接口
 * - Spring Boot会自动扫描并注册为Bean
 * - 与XML映射文件或注解SQL配合使用
 * 
 * @author 智能学习平台开发团队
 * @version 1.0
 * @since 2024-01-01
 */
@Mapper  // MyBatis Mapper注解，标识这是一个数据访问层接口
public interface ExamMapper extends BaseMapper<Exam> {
    
    // TODO: 添加自定义查询方法
    // 例如：
    // List<Exam> selectByStatus(String status);
    // List<Exam> selectByCreateTimeRange(Date startTime, Date endTime);
    // ExamStatistics selectExamStatistics();
    // List<Exam> selectPublishedExams();
    
} 