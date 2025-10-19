package com.cjk.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cjk.entity.PaperQuestion;
import com.cjk.mapper.PaperQuestionMapper;
import com.cjk.service.PaperQuestionService;
import org.springframework.stereotype.Service;

@Service
public class PaperQuestionServiceImpl extends ServiceImpl<PaperQuestionMapper, PaperQuestion> implements PaperQuestionService {
}
