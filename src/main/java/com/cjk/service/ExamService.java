package com.cjk.service;

import com.cjk.entity.ExamRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cjk.vo.ExamRankingVO;
import com.cjk.vo.StartExamVo;
import com.cjk.vo.SubmitAnswerVo;

import java.util.List;

/**
 * 考试服务接口
 */
public interface ExamService extends IService<ExamRecord> {

    ExamRecord gradeExamByAI(Integer examRecordId) throws InterruptedException;

    ExamRecord getExamRecordDetailById(Integer id);


    void submitAnswers(Integer examRecordId, List<SubmitAnswerVo> answers) throws InterruptedException;

    ExamRecord startExam(StartExamVo startExamVo);

    List<ExamRankingVO> examGetRanking(Integer paperId, Integer limit);
}
 