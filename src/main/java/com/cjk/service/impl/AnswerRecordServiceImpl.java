package com.cjk.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cjk.entity.AnswerRecord;
import com.cjk.mapper.AnswerRecordMapper;
import com.cjk.service.AnswerRecordService;
import org.springframework.stereotype.Service;

@Service
public class AnswerRecordServiceImpl extends ServiceImpl<AnswerRecordMapper, AnswerRecord> implements AnswerRecordService {
}

