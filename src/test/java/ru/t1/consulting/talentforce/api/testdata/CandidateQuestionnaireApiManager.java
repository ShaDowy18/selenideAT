package ru.t1.consulting.talentforce.api.testdata;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.api.dto.lkk.AnswerDto;
import ru.t1.consulting.talentforce.api.dto.lkk.UploadFileDto;
import ru.t1.consulting.talentforce.api.endpoint.lk.LkkEndpoint;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.util.List;
import java.util.UUID;

import static ru.t1.consulting.talentforce.TFProject.sql;
import static ru.t1.consulting.talentforce.api.testdata.CandidateQuestionnaireAnswers.generateAnswer;
import static ru.t1.consulting.talentforce.api.testdata.CandidateQuestionnaireAnswers.generateUploadDocuments;

public class CandidateQuestionnaireApiManager {

    @Step("Заполнение и отправка анкеты СБ")
    public void fillingSecurityQuestionnaire(CandidateModel candidate) {
        List<String> filePath = List.of("src/test/resources/file/test_document.docx", "src/test/resources/file/1mb.docx");
        //создание модели пользователя (=кандидата)
        UserModel user = UserModel.builder()
                .id(candidate.getId())
                .user_name(candidate.getLogin())
                .password("1")
                .build();
        sql.setPasswordLKK(user.getId(), user.getPassword());
        //список ID страниц
        List<String> pageId = List.of("8046aa65-d74f-7e46-2e1e-608bcf4d7a7c", "5b907165-6809-1c4b-7e32-60bf1b958aa5", "68f70c94-00b5-0cd4-a2d3-60bf4b53505c",
                "13ee0939-aa44-6cfa-42c4-60bf6365bb9e", "adcb2e12-4a02-47ff-23c7-60f93263984e");
        //создание автозаполненных ответов
        List<String> answerID = sql.createLkkAnswers(candidate);
        //генерация анкеты(страницы+вопросы+ответы)
        List<List<AnswerDto>> answerDtoList = generateAnswer(answerID, candidate);
        //заполнение страниц (с 1 по 4, кроме страницы с документами)
        LkkEndpoint lkkEndpoint = new LkkEndpoint();
        for (int pageNum = 0; pageNum < 4; pageNum++) {
            lkkEndpoint.inputQuestionnairePages(pageNum, UUID.fromString(pageId.get(pageNum)), user, answerDtoList.get(pageNum));
        }
        //сначала нужно подгрузить документы в ЛКК
        List<String> docId = lkkEndpoint.saveFiles(user, filePath);
        //генерация страницы с документами(вопросы+ответы)
        List<UploadFileDto> pageFiles = generateUploadDocuments(docId);
        //отправка анкеты на проверку (заполнение последней страницы с документами)
        lkkEndpoint.inputQuestionnaireLastPage(4, UUID.fromString(pageId.get(4)), user, pageFiles);
    }

}
