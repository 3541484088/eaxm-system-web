package com.cjk.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 试卷实体类 - 考试试卷信息模型
 * 
 * 这是考试系统的核心实体之一，用于管理各种考试试卷
 * 
 * 业务设计：
 * 1. 试卷生命周期：草稿 -> 已发布 -> 已关闭
 * 2. 评分机制：支持自定义及格分数和总分
 * 3. 时间控制：限制考试时长，防止作弊
 * 4. 题目管理：记录试卷包含的题目数量
 * 
 * 数据库设计：
 * - 对应表：exams
 * - 主键：id（继承自BaseEntity）
 * - 索引：name（试卷名称）、status（状态）
 * 
 * 状态流转：
 * DRAFT（草稿） -> PUBLISHED（已发布） -> CLOSED（已关闭）
 * 
 * @author 智能学习平台开发团队
 * @version 1.0
 * @since 2024-01-01
 */
@Data  // Lombok注解：自动生成getter、setter、toString等方法
@TableName("exams")  // MyBatis Plus注解：指定对应的数据库表名
@Schema(description = "试卷信息")
public class Exam extends BaseEntity {
    
    /**
     * 试卷名称
     * 
     * 业务规则：
     * - 必填字段，不能为空
     * - 长度限制：1-100个字符
     * - 支持中文、英文、数字
     * - 建议格式：科目名称 + 考试类型 + 时间
     * 
     * 示例：
     * - "Java基础期末考试"
     * - "2024年春季期中考试"
     * - "数据结构与算法测试"
     */
    @Schema(description = "试卷名称", 
            example = "Java基础期末考试",
            maxLength = 100)
    private String name; // 试卷名称
    
    /**
     * 试卷描述
     * 
     * 业务用途：
     * - 详细说明试卷的考试内容和要求
     * - 提供考试说明和注意事项
     * - 帮助考生了解考试范围
     * 
     * 内容建议：
     * - 考试范围说明
     * - 题型分布介绍
     * - 评分标准说明
     * - 考试注意事项
     */
    @Schema(description = "试卷描述，包含考试说明和要求", 
            example = "本次考试涵盖Java基础语法、面向对象编程、集合框架等内容")
    private String description; // 试卷描述
    
    /**
     * 考试时长（分钟）
     * 
     * 业务规则：
     * - 必填字段，必须大于0
     * - 单位：分钟
     * - 建议范围：30-180分钟
     * - 用于前端倒计时显示
     * 
     * 时间控制：
     * - 前端根据此字段显示倒计时
     * - 超时自动提交试卷
     * - 防止考试时间过长影响其他安排
     */
    @Schema(description = "考试时长，单位：分钟", 
            example = "120",
            minimum = "1",
            maximum = "480")
    private Integer duration; // 考试时长（分钟）
    
    /**
     * 及格分数
     * 
     * 业务规则：
     * - 必填字段，必须大于等于0
     * - 不能超过总分
     * - 用于判断考试是否通过
     * 
     * 评分逻辑：
     * - 考生得分 >= passScore：通过
     * - 考生得分 < passScore：不通过
     * - 前端显示：绿色（通过）/ 红色（不通过）
     */
    @Schema(description = "及格分数，用于判断考试是否通过", 
            example = "60",
            minimum = "0")
    @TableField("pass_score")  // 指定数据库字段名，处理驼峰命名转换
    private Integer passScore; // 及格分数
    
    /**
     * 试卷总分
     * 
     * 业务规则：
     * - 必填字段，必须大于0
     * - 等于所有题目分值的总和
     * - 用于计算得分百分比
     * 
     * 计算方式：
     * - 总分 = Σ(题目分值)
     * - 系统自动计算，也可手动设置
     * - 用于前端显示得分比例
     */
    @Schema(description = "试卷总分，等于所有题目分值之和", 
            example = "100",
            minimum = "1")
    @TableField("total_score")  // 指定数据库字段名
    private Integer totalScore; // 总分
    
    /**
     * 题目数量
     * 
     * 业务用途：
     * - 记录试卷包含的题目总数
     * - 用于前端显示题目进度
     * - 便于统计和分析
     * 
     * 计算方式：
     * - 系统自动统计
     * - 等于试卷关联的题目记录数
     * - 实时更新，保持数据一致性
     */
    @Schema(description = "题目数量，试卷包含的题目总数", 
            example = "50",
            minimum = "1")
    @TableField("question_count")  // 指定数据库字段名
    private Integer questionCount; // 题目数量
    
    /**
     * 试卷状态
     * 
     * 状态定义：
     * - DRAFT：草稿状态，可以编辑题目
     * - PUBLISHED：已发布，学生可以参加考试
     * - CLOSED：已关闭，考试结束，不可再参加
     * 
     * 状态流转：
     * 1. 创建试卷 -> DRAFT
     * 2. 编辑完成，发布 -> PUBLISHED
     * 3. 考试结束 -> CLOSED
     * 
     * 业务规则：
     * - 只有PUBLISHED状态的试卷学生才能参加
     * - CLOSED状态的试卷不能再修改
     * - 状态变更需要权限验证
     */
    @Schema(description = "试卷状态", 
            example = "PUBLISHED",
            allowableValues = {"DRAFT", "PUBLISHED", "CLOSED"})
    private String status; // 试卷状态：DRAFT(草稿)、PUBLISHED(已发布)、CLOSED(已关闭)

} 