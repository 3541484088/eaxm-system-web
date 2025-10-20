package com.cjk.service.impl;

import com.cjk.entity.ExamRecord;
import com.cjk.mapper.ExamRecordMapper;
import com.cjk.service.ExamRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 考试记录Service实现类
 * 实现考试记录相关的业务逻辑
 */
@Transactional
@Service
public class ExamRecordServiceImpl extends ServiceImpl<ExamRecordMapper, ExamRecord> implements ExamRecordService {

}