package com.cjk.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 基础实体类 - 所有实体类的父类
 * 
 * 设计目的：
 * 1. 统一管理所有实体的公共字段（id、创建时间、修改时间、逻辑删除）
 * 2. 减少代码重复，提高开发效率
 * 3. 统一审计字段的命名和类型
 * 4. 支持逻辑删除功能
 * 
 * MyBatis Plus 注解教学：
 * 1. @TableId：标识主键字段，type = IdType.AUTO表示数据库自增
 * 2. @TableField：字段映射配置，处理驼峰命名转换
 * 3. @JsonIgnore：JSON序列化时忽略该字段，保护敏感信息
 * 
 * 审计字段设计：
 * - createTime：记录创建时间，用于数据追溯
 * - updateTime：记录最后修改时间，用于数据同步
 * - isDeleted：逻辑删除标记，0=正常，1=已删除
 * 
 * 继承使用：
 * 所有业务实体类都应该继承此类，获得统一的审计功能
 * 例如：User extends BaseEntity
 * 
 * @author 智能学习平台开发团队
 * @version 1.0
 * @since 2024-01-01
 */
@Data  // Lombok注解：自动生成getter、setter、toString、equals、hashCode方法
public class BaseEntity implements Serializable {

    /**
     * 主键ID
     * 
     * 数据库设计：
     * - 类型：BIGINT（64位整数）
     * - 策略：AUTO_INCREMENT（数据库自增）
     * - 范围：1 到 9223372036854775807
     * 
     * MyBatis Plus配置：
     * - @TableId：标识为主键字段
     * - type = IdType.AUTO：使用数据库自增策略
     * - value = "id"：指定数据库字段名
     */
    @Schema(description = "主键ID，数据库自增")
    @TableId(value = "id", type = IdType.AUTO)  // MyBatis Plus主键注解
    private Long id;

    /**
     * 创建时间
     * 
     * 业务用途：
     * - 记录数据创建的时间点
     * - 用于数据审计和追溯
     * - 支持按时间范围查询
     * 
     * 数据类型选择：
     * - 使用Date类型兼容性更好
     * - 数据库存储为DATETIME格式
     * - 前端显示格式：yyyy-MM-dd HH:mm:ss
     */
    @Schema(description = "创建时间，格式：yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 修改时间
     * 
     * 业务用途：
     * - 记录数据最后修改的时间点
     * - 用于数据同步和版本控制
     * - 支持增量数据更新
     * 
     * JSON序列化控制：
     * - @JsonIgnore：在API响应中隐藏此字段
     * - 原因：修改时间通常不需要返回给前端
     * - 减少网络传输数据量
     */
    @Schema(description = "修改时间，API响应中不返回")
    @JsonIgnore  // JSON序列化时忽略此字段
    private Date updateTime;

    /**
     * 逻辑删除标记
     * 
     * 逻辑删除 vs 物理删除：
     * - 物理删除：直接从数据库删除记录，无法恢复
     * - 逻辑删除：只标记删除状态，数据仍保留在数据库中
     * 
     * 逻辑删除优势：
     * 1. 数据安全：误删数据可以恢复
     * 2. 审计要求：满足数据保留政策
     * 3. 关联查询：保持外键关系完整性
     * 
     * 字段值含义：
     * - 0：正常状态，未删除
     * - 1：已删除状态
     * 
     * MyBatis Plus配置：
     * - @TableField：指定数据库字段名
     * - 配合@TableLogic注解实现自动逻辑删除
     */
    @Schema(description = "逻辑删除标记，0=正常，1=已删除")
    @TableField("is_deleted")  // 指定数据库字段名
    private Byte isDeleted;

}