package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.CheckListTab;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.refresh;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.TFProject.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Вкладки")
@Story("Вкладка \"Чек-лист\"")
@Disabled("С 82 релиза данный функционал удалён.")
public class CheckListTabTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private VacancyModel addVacancy;
    private String skill;
    private String scale;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        addVacancy = vacancyManager.createVacancy();
        skill = sql.getSQLVacancies().getListKeySkillOnVacancy(vacancy.getId()).get(0);
    }

    @AfterEach
    public void cleanTD() {
        sql.deleteIRQuestion(skill);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
        vacancyManager.deleteVacancy(addVacancy);
    }

    @Test
    @AllureId("469")
    @DisplayName("ТК1. Работа с сабпанелью Чек-лист (Кандидат привязан к одной вакансии)")
    public void workingWithCheckListSubPanelVacancy() {
        step("Генерация \"IR Вопросов\"", () -> {
            sql.addIRQuestion(SQL.QuestionType.LINE_ANSWER, skill, vacancy.getAssigned_user_id());
            sql.addIRQuestion(SQL.QuestionType.BOOL_ANSWER, skill, vacancy.getAssigned_user_id());
            sql.addIRQuestion(SQL.QuestionType.MULTIENUM_ANSWER, skill, vacancy.getAssigned_user_id());
            sql.addIRQuestion(SQL.QuestionType.SCALE_ANSWER, skill, vacancy.getAssigned_user_id());
            sql.addIRQuestion(SQL.QuestionType.DATE_ANSWER, skill, vacancy.getAssigned_user_id());
            sql.addIRQuestion(SQL.QuestionType.DATETIME_ANSWER, skill, vacancy.getAssigned_user_id());
            scale = String.valueOf(gtd.getValueX());
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        });

        CheckListTab checkListTab = openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(CandidateViewPage.Tabs.CHECKLIST)
                .getCheckListTab()
                .checkVacanciesList(vacancy.getName())
                .openVacancyInCheckList(vacancy.getName())
                .checkQuestionBlockInCheckList("Общий")
                .checkQuestionBlockInCheckList("Мотивация")
                .checkQuestionBlockInCheckList("Опыт работы")
                .checkQuestionBlockInCheckList("Оценка навыков")
                .checkQuestionBlockInCheckList("Оценка кандидата");
        checkListTab
                .getQuestionBlock("Общий")
                .chooseAnswerOption("Готовность к переезду", "Да")
                .chooseAnswerOption("Готовность к удалённой работе", "Да")
                .chooseAnswerOption("Готовность к переработкам", "Нет")
                .fillTextAnswer("С какими задачами работал/а на прошлом месте работы?", "Автотестирование");
        checkListTab
                .getQuestionBlock("Мотивация")
                .fillTextAnswer("Какое направление дальнейшего развития для себя рассматриваете?", "Автотестирование")
                .fillTextAnswer("Что ожидаете от нового работодателя?", "Высокая ЗП");
        checkListTab
                .getQuestionBlock("Опыт работы")
                .fillInputAnswer("Макс. уровень дохода", "100000")
                .fillInputAnswer("Причина ухода", "Не было развития")
                .fillInputAnswer("Причина выбора", "Хорошие перспективы роста");
        checkListTab
                .getQuestionBlock("Оценка навыков")
                .fillInputAnswer(skill + "-line_answer", "Автотест однострочного ответа")
                .fillMultiEnumAnswer(skill + "-multienum_answer", "Да - " + skill, "Нет - " + skill)
                .chooseScaleAnswer(skill + "-scale_answer", scale)
                .fillDateAnswer(skill + "-date_answer", "01.01.2021")
                .fillBoolAnswer(skill + "-bool_answer")
                .fillDateTimeAnswer(skill + "-datetime_answer");
        checkListTab
                .getQuestionBlock("Оценка кандидата")
                .chooseRatingAnswer("Рекрутер", "2")
                .chooseRatingAnswer("Директор проекта", "3")
                .chooseRatingAnswer("Внешний Заказчик", "2");
        checkListTab
                .saveCheckList()
                .goToTab(CandidateViewPage.Tabs.RESUME)
                .getResumeTab()
                .checkDesiredPosition(candidate);
        refresh();
        page(CandidateViewPage.class)
                .goToTab(CandidateViewPage.Tabs.CHECKLIST)
                .getCheckListTab()
                .openVacancyInCheckList(vacancy.getName())
                .getQuestionBlock("Оценка кандидата")
                .checkRatingAnswer("Рекрутер", 2)
                .checkRatingAnswer("Директор проекта", 3)
                .checkRatingAnswer("Внешний Заказчик", 2);
    }

    @Test
    @AllureId("967")
    @DisplayName("ТК2. Работа с сабпанелью Чек-лист (Кандидат привязан к нескольким вакансиям")
    public void workingWithCheckListSubPanelSomeVacancies() {
        step("Подготовка ТД", () -> {
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
            new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), addVacancy.getId());

        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(CandidateViewPage.Tabs.CHECKLIST)
                .getCheckListTab()
                .checkVacanciesList(vacancy.getName(), addVacancy.getName());
    }

    @Test
    @AllureId("1405")
    @DisplayName("ТК3. Работа с сабпанелью Чек-лист (Кандидат НЕ привязан к вакансии)")
    public void workingWithCheckListSubPanelAbsenceVacancy() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(CandidateViewPage.Tabs.CHECKLIST)
                .getCheckListTab()
                .checkAbsenceOfCheckLists();
    }
}
