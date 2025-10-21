package com.cjk.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cjk.common.Result;
import com.cjk.entity.AnswerRecord;
import com.cjk.entity.ExamRecord;
import com.cjk.entity.Paper;
import com.cjk.mapper.ExamRecordMapper;
import com.cjk.service.AnswerRecordService;
import com.cjk.service.ExamRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cjk.service.PaperService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 考试记录Service实现类
 * 实现考试记录相关的业务逻辑
 */
@Transactional
@Service
public class ExamRecordServiceImpl extends ServiceImpl<ExamRecordMapper, ExamRecord> implements ExamRecordService {

    private final PaperService paperService;
    @Autowired
    private AnswerRecordService answerRecordService;

    public ExamRecordServiceImpl(PaperService paperService) {
        this.paperService = paperService;
    }

    @Override
    public void pageQueryExamRecord(Page<ExamRecord> examRecordList, String studentName, Integer status, String startDate, String endDate) {
        LambdaQueryWrapper<ExamRecord> queryWrapper = new LambdaQueryWrapper<>();
        String strStatus = null;
        if (status != null) {
           strStatus = switch (status) {
                case 0 -> "进行中";
                case 1 -> "已完成";
                case 2 -> "已批阅";
                default -> null;
            };
        }
            queryWrapper.like(ObjectUtils.isNotEmpty(studentName), ExamRecord::getStudentName, studentName)
                .eq(ObjectUtils.isNotEmpty(strStatus), ExamRecord::getStatus,strStatus)
                .ge(ObjectUtils.isNotEmpty(startDate), ExamRecord::getStartTime, startDate)
                .le(ObjectUtils.isNotEmpty(endDate), ExamRecord::getEndTime, endDate);
            page(examRecordList,queryWrapper);
            if (ObjectUtils.isEmpty(examRecordList.getRecords())){
                return;
            }

        List<Integer> paperIdList = examRecordList.getRecords().stream().map(ExamRecord::getExamId).toList();
        List<Paper> paperList =paperService.listByIds(paperIdList);
        Map<Long, Paper> paperMap = paperList.stream().collect(Collectors.toMap(Paper::getId, p -> p));
        examRecordList.getRecords().forEach(examRecord -> examRecord.setPaper(paperMap.get(examRecord.getExamId().longValue())));
    }

    @Override
    public void removeExamRecordById(Integer id) {
        ExamRecord examRecord = getById(id);
        if ("进行中".equals(examRecord.getStatus())){
            throw new RuntimeException("正在考试中，无法直接删除！");
        }
        //删除自身数据，同时删除答题记录
        removeById(id);
        answerRecordService.remove(new LambdaQueryWrapper<AnswerRecord>().eq(AnswerRecord::getExamRecordId,id));
    }
}