package com.cjk.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cjk.entity.ExamRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cjk.vo.StartExamVo;
import com.cjk.vo.SubmitAnswerVo;


import java.util.List;

/**
 * 考试记录Service接口
 * 定义考试记录相关的业务方法
 */
public interface ExamRecordService extends IService<ExamRecord> {


    void pageQueryExamRecord(Page<ExamRecord> examRecordList, String studentName, Integer status, String startDate, String endDate);

    void removeExamRecordById(Integer id);
}