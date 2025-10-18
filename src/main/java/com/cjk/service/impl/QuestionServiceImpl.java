package com.cjk.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cjk.controller.QuestionController;
import com.cjk.entity.Question;
import com.cjk.entity.QuestionAnswer;
import com.cjk.entity.QuestionChoice;
import com.cjk.mapper.QuestionAnswerMapper;
import com.cjk.mapper.QuestionChoiceMapper;
import com.cjk.mapper.QuestionMapper;
import com.cjk.service.QuestionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cjk.vo.QuestionPageQueryVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 题目Service实现类
 * 实现题目相关的业务逻辑
 */
@Slf4j
@Service
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    @Autowired
    private QuestionChoiceMapper questionChoiceMapper;
    @Autowired
    private QuestionAnswerMapper questionAnswerMapper;

    @Override
    public void questionPageQuery(Page<Question> questionPageQuery, QuestionPageQueryVo questionPageQueryVo) {
        LambdaQueryWrapper<Question> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(!ObjectUtils.isEmpty(questionPageQueryVo.getCategoryId()), Question::getCategoryId, questionPageQueryVo.getCategoryId())
                    .eq(!ObjectUtils.isEmpty(questionPageQueryVo.getType()), Question::getType, questionPageQueryVo.getType())
                    .like(!ObjectUtils.isEmpty(questionPageQueryVo.getKeyword()), Question::getTitle, questionPageQueryVo.getKeyword())
                    .eq(!ObjectUtils.isEmpty(questionPageQueryVo.getDifficulty()), Question::getDifficulty, questionPageQueryVo.getDifficulty())
                    .orderByDesc(Question::getCreateTime);
                    page(questionPageQuery, queryWrapper);

        if(ObjectUtils.isEmpty(questionPageQuery.getRecords())){
            return;
        }

        List<Long> questionIdList = questionPageQuery.getRecords().stream().map(Question::getId).collect(Collectors.toList());

        LambdaQueryWrapper<QuestionChoice> questionChoiceWrapper = new LambdaQueryWrapper<>();
        questionChoiceWrapper.in(QuestionChoice::getQuestionId, questionIdList);
        List<QuestionChoice> questionChoiceList = questionChoiceMapper.selectList(questionChoiceWrapper);

        LambdaQueryWrapper<QuestionAnswer> questionAnswerWrapper = new LambdaQueryWrapper<>();
        questionAnswerWrapper.in(QuestionAnswer::getQuestionId, questionIdList);
        List<QuestionAnswer> questionAnswerList = questionAnswerMapper.selectList(questionAnswerWrapper);

        Map<Long, List<QuestionChoice>> questionChoiceMap = questionChoiceList.stream().collect(Collectors.groupingBy(QuestionChoice::getQuestionId));
        Map<Long, QuestionAnswer> questionAnswerMap = questionAnswerList.stream().collect(Collectors.toMap(QuestionAnswer::getQuestionId, questionAnswer -> questionAnswer));

        questionPageQuery.getRecords().forEach(question -> {
            question.setAnswer(questionAnswerMap.get(question.getId()));
            if(question.getType().equals("CHOICE")) {
                List<QuestionChoice> questionChoices = questionChoiceMap.get(question.getId());
                questionChoices.sort(Comparator.comparingInt(QuestionChoice::getSort));
                question.setChoices(questionChoices);
            }
        });

    }
}