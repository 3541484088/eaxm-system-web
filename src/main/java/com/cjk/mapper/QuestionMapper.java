package com.cjk.mapper;


import com.cjk.entity.Question;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 题目数据访问层接口 - 题目表的数据操作
 * 
 * 功能说明：
 * 1. 继承MyBatis Plus的BaseMapper，获得基础CRUD操作
 * 2. 提供题目相关的数据库操作方法
 * 3. 支持复杂查询和自定义SQL
 * 4. 处理题目数据的增删改查
 * 
 * MyBatis Plus BaseMapper 提供的方法：
 * - insert(T entity)：插入单条记录
 * - deleteById(Serializable id)：根据主键删除
 * - updateById(T entity)：根据主键更新
 * - selectById(Serializable id)：根据主键查询
 * - selectList(Wrapper<T> queryWrapper)：条件查询列表
 * - selectPage(IPage<T> page, Wrapper<T> queryWrapper)：分页查询
 * 
 * 数据库表：questions
 * 主键：id（自增）
 * 索引：category_id（分类ID）、type（题目类型）、difficulty（难度）
 * 
 * 业务查询需求：
 * - 根据分类查询题目列表
 * - 根据难度查询题目
 * - 根据试卷ID查询关联题目
 * - 题目统计信息查询
 * 
 * @author 智能学习平台开发团队
 * @version 1.0
 * @since 2024-01-01
 */
public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 查询每个类别的题目数量
     * 
     * 功能说明：
     * 1. 统计每个分类下的题目数量
     * 2. 用于分类管理页面显示题目统计
     * 3. 支持数据分析和报表生成
     * 
     * SQL说明：
     * - SELECT category_id, COUNT(*) count：选择分类ID和题目数量
     * - FROM questions：从题目表查询
     * - WHERE is_deleted=0：过滤已删除的题目
     * - GROUP BY category_id：按分类ID分组统计
     * 
     * 返回结果：
     * - Map的key为"category_id"和"count"
     * - category_id：分类ID（Long类型）
     * - count：该分类下的题目数量（Long类型）
     * 
     * @return 分类题目数量统计列表，每个Map包含category_id和count字段
     */
    @Select("SELECT category_id, COUNT(*) count FROM questions where is_deleted=0 GROUP BY category_id")
    List<Map<String,Long>> selectQuestionCountByCategory();

    /**
     * 根据试卷ID查询题目列表
     * 
     * 功能说明：
     * 1. 查询指定试卷包含的所有题目
     * 2. 支持试卷预览和考试功能
     * 3. 返回完整的题目信息（包括选项、答案等）
     * 
     * 业务场景：
     * - 学生参加考试时加载题目
     * - 教师预览试卷内容
     * - 试卷编辑时显示题目列表
     * 
     * 关联查询：
     * 此方法通常需要关联查询以下信息：
     * - 题目基本信息（title、type、difficulty等）
     * - 选择题选项（QuestionChoice）
     * - 题目答案（QuestionAnswer）
     * - 题目分类（Category）
     * 
     * 注意：此方法需要在XML文件中定义具体的SQL实现
     * 
     * @param paperId 试卷ID，用于查询该试卷的题目
     * @return 题目列表，包含完整的题目信息
     */
    List<Question>selectQueryQuestionListByPaperId(Integer paperId);

} 