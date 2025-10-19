package com.cjk.mapper;


import com.cjk.entity.Question;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 题目Mapper接口
 * 继承MyBatis Plus的BaseMapper，提供基础的CRUD操作
 */
public interface QuestionMapper extends BaseMapper<Question> {

    /**
     * 查询每个类别的题目数量
     * @return
     */
    @Select("SELECT category_id, COUNT(*) count FROM questions where is_deleted=0 GROUP BY category_id")
    List<Map<String,Long>> selectQuestionCountByCategory();

    /**
     * 根据试卷ID查询题目列表
     * @param paperId
     * @return
     */
    List<Question>selectQueryQuestionListByPaperId(Integer paperId);

} 