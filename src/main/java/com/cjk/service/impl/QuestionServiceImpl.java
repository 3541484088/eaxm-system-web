package com.cjk.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cjk.common.CacheConstants;
import com.cjk.config.properties.KimiProperties;
import com.cjk.controller.QuestionController;
import com.cjk.entity.PaperQuestion;
import com.cjk.entity.Question;
import com.cjk.entity.QuestionAnswer;
import com.cjk.entity.QuestionChoice;
import com.cjk.mapper.PaperQuestionMapper;
import com.cjk.mapper.QuestionAnswerMapper;
import com.cjk.mapper.QuestionChoiceMapper;
import com.cjk.mapper.QuestionMapper;
import com.cjk.service.KimiAiService;
import com.cjk.service.QuestionService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cjk.utils.ExcelUtil;
import com.cjk.utils.RedisUtils;
import com.cjk.vo.AiGenerateRequestVo;
import com.cjk.vo.QuestionImportVo;
import com.cjk.vo.QuestionPageQueryVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.time.Duration;
import java.util.*;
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
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private PaperQuestionMapper paperQuestionMapper;
    @Autowired
    private KimiAiService kimiAiService;

    @Override
    public void questionPageQuery(Page<Question> questionPageQuery, QuestionPageQueryVo questionPageQueryVo) {
        LambdaQueryWrapper<Question> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(!ObjectUtils.isEmpty(questionPageQueryVo.getCategoryId()), Question::getCategoryId, questionPageQueryVo.getCategoryId())
                .eq(!ObjectUtils.isEmpty(questionPageQueryVo.getType()), Question::getType, questionPageQueryVo.getType())
                .like(!ObjectUtils.isEmpty(questionPageQueryVo.getKeyword()), Question::getTitle, questionPageQueryVo.getKeyword())
                .eq(!ObjectUtils.isEmpty(questionPageQueryVo.getDifficulty()), Question::getDifficulty, questionPageQueryVo.getDifficulty())
                .orderByDesc(Question::getCreateTime);
        page(questionPageQuery, queryWrapper);

//        if(ObjectUtils.isEmpty(questionPageQuery.getRecords())){
//            return;
//        }
//
//        List<Long> questionIdList = questionPageQuery.getRecords().stream().map(Question::getId).collect(Collectors.toList());
//
//        LambdaQueryWrapper<QuestionChoice> questionChoiceWrapper = new LambdaQueryWrapper<>();
//        questionChoiceWrapper.in(QuestionChoice::getQuestionId, questionIdList);
//        List<QuestionChoice> questionChoiceList = questionChoiceMapper.selectList(questionChoiceWrapper);
//
//        LambdaQueryWrapper<QuestionAnswer> questionAnswerWrapper = new LambdaQueryWrapper<>();
//        questionAnswerWrapper.in(QuestionAnswer::getQuestionId, questionIdList);
//        List<QuestionAnswer> questionAnswerList = questionAnswerMapper.selectList(questionAnswerWrapper);
//
//        Map<Long, List<QuestionChoice>> questionChoiceMap = questionChoiceList.stream().collect(Collectors.groupingBy(QuestionChoice::getQuestionId));
//        Map<Long, QuestionAnswer> questionAnswerMap = questionAnswerList.stream().collect(Collectors.toMap(QuestionAnswer::getQuestionId, questionAnswer -> questionAnswer));
//
//        questionPageQuery.getRecords().forEach(question -> {
//            question.setAnswer(questionAnswerMap.get(question.getId()));
//            if(question.getType().equals("CHOICE")) {
//                List<QuestionChoice> questionChoices = questionChoiceMap.get(question.getId());
//                if(questionChoices != null) {
//                    questionChoices.sort(Comparator.comparingInt(QuestionChoice::getSort));
//                    question.setChoices(questionChoices);
//                }
//            }
        fillQuestionChoiceAndAnswer(questionPageQuery.getRecords());
    }

    @Override
    public Question getQuestionById(Long id) {
        Question question = getById(id);
        if(question == null) {
            throw new RuntimeException("题目不存在");
        }
        new Thread(() -> increateQuestionScore(id)).start();
        return question;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveQuestion(Question question) {
        LambdaQueryWrapper<Question> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Question::getType, question.getType());
        queryWrapper.eq(Question::getTitle, question.getTitle());
        Long count = count(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("该题已存在");
        }
        save(question);
        QuestionAnswer questionAnswer =question.getAnswer();
        questionAnswer.setQuestionId(question.getId());
        if(question.getChoices().equals("CHOICE")){
            List<QuestionChoice> questionChoices = question.getChoices();
            log.info("我想看看选项是什么样的questionChoices:{}",questionChoices);
            StringBuilder keywords = new StringBuilder();
            for (int i = 0; i <questionChoices.size(); i++) {
                QuestionChoice choice = questionChoices.get(i);
                choice.setSort(i);
                choice.setQuestionId(question.getId());
                questionChoiceMapper.insert(choice);
                if (choice.getIsCorrect()){
                    if (keywords.length() > 0){
                        keywords.append(",");
                    }
                    keywords.append((char)('A'+i));
                }
            }
        }

    }

    @Override
    public void updateQuestion(Long id, Question question) {
        LambdaQueryWrapper<Question> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Question::getTitle, question.getTitle());
        queryWrapper.eq(Question::getId,question.getId());
        Long count = count(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("该题已存在");
        }
        updateById(question);
        QuestionAnswer questionAnswer =question.getAnswer();
        if(question.getType().equals("CHOICE")){
            questionChoiceMapper.delete(new LambdaQueryWrapper<QuestionChoice>().eq(QuestionChoice::getQuestionId, question.getId()));
            StringBuilder keywords = new StringBuilder();
            for (int i = 0; i <question.getChoices().size(); i++) {
                QuestionChoice choice = question.getChoices().get(i);
                choice.setId(null);
                choice.setSort(i);
                choice.setQuestionId(question.getId());
                questionChoiceMapper.insert(choice);
                if (choice.getIsCorrect()){
                    if (keywords.length() > 0){
                        keywords.append(",");
                    }
                    keywords.append((char)('A'+i));
                }
            }
            questionAnswerMapper.updateById(questionAnswer);
        }
    }

    @Override
    public void removeQuestionById(Long id) {
         LambdaQueryWrapper<PaperQuestion> queryWrapper = new LambdaQueryWrapper<>();
         queryWrapper.eq(PaperQuestion::getQuestionId,id);
         Long count = paperQuestionMapper.selectCount(queryWrapper);
         if (count > 0) {
             throw new RuntimeException("该题目已添加到试卷中，无法删除");
         }
         removeById(id);
         questionChoiceMapper.delete(new LambdaQueryWrapper<QuestionChoice>().eq(QuestionChoice::getQuestionId, id));
         questionAnswerMapper.delete(new LambdaQueryWrapper<QuestionAnswer>().eq(QuestionAnswer::getQuestionId, id));

    }

    @Override
    public List<Question> getPopularQuestions(Integer size) {
        List<Question> popularQuestionList = new ArrayList<>();
        Set<Object> popularIdList = redisUtils.zReverseRange(CacheConstants.POPULAR_QUESTIONS_KEY, 0, size - 1);
        List<Long> longList = popularIdList.stream().map(id -> Long.valueOf(id.toString())).collect(Collectors.toList());
        if (ObjectUtils.isNotEmpty(popularIdList)){
            for(Long id : longList){
                Question question = getQuestionById(id);
                if(question != null){
                    popularQuestionList.add(question);
                }
            }
        }
        int difference = size - popularIdList.size();
        if (difference > 0) {
            LambdaQueryWrapper<Question> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByDesc(Question::getCreateTime);
            queryWrapper.notIn(ObjectUtils.isNotEmpty(longList), Question::getId, longList);
            queryWrapper.last("limit " + difference);
            List<Question> questionList = list(queryWrapper);
            popularQuestionList.addAll(questionList);
        }
         fillQuestionChoiceAndAnswer(popularQuestionList);
        return popularQuestionList;
    }

    @Override
    public List<QuestionImportVo> previewExcel(MultipartFile file) throws IOException {
        if(file.isEmpty()){
            throw new RuntimeException("上传文件不能为空");
        }
        String fileName = file.getOriginalFilename();
        if (!fileName.endsWith(".xlsx")&& !fileName.endsWith(".xls")) {
            throw new RuntimeException("上传文件格式错误");
        }
        List<QuestionImportVo> questionImportVoList = ExcelUtil.parseExcel(file);

        return questionImportVoList;
    }

    @Override
    public int saveBatchQuestion(List<QuestionImportVo> questions) {
        if (questions == null || questions.isEmpty()){
            throw new RuntimeException("导入的题目集合为空！");
        }
        int successCount = 0;
        for (QuestionImportVo questionImportVo : questions) {
            try {
                Question question = new Question();
                BeanUtils.copyProperties(questionImportVo, question);
                if (question.getType().equals("CHOICE")){
                    List<QuestionChoice> choices = new ArrayList<>(questionImportVo.getChoices().size());
                    for (int i = 0; i < questionImportVo.getChoices().size(); i++) {
                        QuestionChoice choice = new QuestionChoice();
                        choice.setContent(questionImportVo.getChoices().get(i).getContent());
                        choice.setIsCorrect(questionImportVo.getChoices().get(i).getIsCorrect());
                       choice.setSort(questionImportVo.getChoices().get(i).getSort());
//                        choice.setSort(i);
                        choices.add(choice);
                    }
                    question.setChoices(choices);
                }
                QuestionAnswer questionAnswer = new QuestionAnswer();
                if (questionImportVo.getType().equals("JUDGE")){
                    questionAnswer.setAnswer(questionImportVo.getAnswer().toUpperCase());
                }else {
                questionAnswer.setAnswer(questionImportVo.getAnswer());
                }
                questionAnswer.setKeywords(questionImportVo.getKeywords());
                question.setAnswer(questionAnswer);
                saveQuestion(question);
                successCount++;
            } catch (Exception e) {
                log.error("导入题目失败：{}",e.getMessage());
            }
        }
        return successCount;
    }



    public void increateQuestionScore(Long questionId) {
      Double score=redisUtils.zIncrementScore(CacheConstants.POPULAR_QUESTIONS_KEY,questionId,1.0);
    }

    private void fillQuestionChoiceAndAnswer(List<Question> questionList) {
        if (questionList == null || questionList.size() == 0) {
            return;
        }
        List<Long> ids = questionList.stream().map(Question::getId).collect(Collectors.toList());
        List<QuestionChoice> questionChoiceList =
                questionChoiceMapper.selectList(new LambdaQueryWrapper<QuestionChoice>().in(QuestionChoice::getQuestionId,ids));
        List<QuestionAnswer> questionAnswers =
                questionAnswerMapper.selectList(new LambdaQueryWrapper<QuestionAnswer>().in(QuestionAnswer::getQuestionId,ids));
        Map<Long, List<QuestionChoice>> questionChoiceMap =
                questionChoiceList.stream().collect(Collectors.groupingBy(QuestionChoice::getQuestionId));
        Map<Long, QuestionAnswer> answerMap =
                questionAnswers.stream().collect(Collectors.toMap(QuestionAnswer::getQuestionId, a -> a));
        questionList.forEach(question -> {
            question.setAnswer(answerMap.get(question.getId()));
            if ("CHOICE".equals(question.getType())){
                List<QuestionChoice> questionChoices = questionChoiceMap.get(question.getId());
                if (questionChoices == null) {
                    return;
                }
                questionChoices.sort(Comparator.comparingInt(QuestionChoice::getSort));
                question.setChoices(questionChoices);
            }
        });
    }

    @Override
    public List<QuestionImportVo> generateQuestionsByAi(AiGenerateRequestVo request) throws InterruptedException {
        //1. 校验工作
        //2. 调用方法生成提示词
        String prompt = kimiAiService.buildPrompt(request);
        //3. 调用kimi调用方法获取结果
        String content = kimiAiService.callKimiAI(prompt);
        //4. 结果内容解析
        int startIndex = content.indexOf("```json");
        int endIndex = content.lastIndexOf("```");
        //保证有数据，且下标正确！
        if (startIndex != -1 && endIndex != -1 && startIndex < endIndex) {
            //获取真正结果
            String realResult = content.substring(startIndex+7,endIndex);
            System.out.println("realResult = " + realResult);
            JSONObject jsonObject = JSONObject.parseObject(realResult);
            JSONArray questions = jsonObject.getJSONArray("questions");
            List<QuestionImportVo> questionImportVoList = new ArrayList<>();
            for (int i = 0; i < questions.size(); i++) {
                //获取对象
                JSONObject questionJson = questions.getJSONObject(i);
                QuestionImportVo questionImportVo = new QuestionImportVo();
                questionImportVo.setTitle(questionJson.getString("title"));
                questionImportVo.setType(questionJson.getString("type"));
                questionImportVo.setMulti(questionJson.getBoolean("multi"));
                questionImportVo.setDifficulty(questionJson.getString("difficulty"));
                questionImportVo.setScore(questionJson.getInteger("score"));
                questionImportVo.setAnalysis(questionJson.getString("analysis"));
                questionImportVo.setCategoryId(request.getCategoryId());

                //选择题处理选项
                if ("CHOICE".equals(questionImportVo.getType())) {
                    JSONArray choices = questionJson.getJSONArray("choices");
                    List<QuestionImportVo.ChoiceImportDto> choiceImportDtoList = new ArrayList<>(choices.size());
                    for (int i1 = 0; i1 < choices.size(); i1++) {
                        JSONObject choicesJSONObject = choices.getJSONObject(i1);
                        QuestionImportVo.ChoiceImportDto choiceImportDto = new QuestionImportVo.ChoiceImportDto();
                        choiceImportDto.setContent(choicesJSONObject.getString("content"));
                        choiceImportDto.setIsCorrect(choicesJSONObject.getBoolean("isCorrect"));
                        choiceImportDto.setSort(choicesJSONObject.getInteger("sort"));
                        choiceImportDtoList.add(choiceImportDto);
                    }
                    questionImportVo.setChoices(choiceImportDtoList);
                }
                //答案 [判断题！ TRUE |FALSE  false true  f  t 是 否]
                questionImportVo.setAnswer(questionJson.getString("answer"));
                questionImportVoList.add(questionImportVo);
            }
            return questionImportVoList;
        }
        throw new RuntimeException("ai生成题目json数据结构错误，无法正常解析！数据为：%s".formatted(content));
    }


}