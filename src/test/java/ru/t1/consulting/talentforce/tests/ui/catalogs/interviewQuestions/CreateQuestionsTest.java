package ru.t1.consulting.talentforce.tests.ui.catalogs.interviewQuestions;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.IrQuestions.IrQuestionDetailViewPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.IrQuestions.IrQuestionEditViewPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.IrQuestions.IrQuestionsPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.administrationPanel.References.IrQuestions.IrQuestionEditViewPage.QuestionFields.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-1806")
@Disabled("Устаревший функционал")
@Priority(PriorityLevel.MEDIUM)
@Epic("Справочники")
@Feature("Вопросы для собеседования")
@DisplayName("Создание вопросов анкеты кандидата")
public class CreateQuestionsTest extends BaseTest {

    private UserModel user;
    private String skill;
    private String questionId;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        skill = sql.getRandomSkill().getName();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        sql.deleteIRQuestionById(questionId);
    }

    @Test
    @AllureId("963")
    @DisplayName("ТК1. Создание вопросов для собеседования")
    public void createQuestionsForInterview() {
        IrQuestionEditViewPage createQuestion = openPage(user, IrQuestionsPage.class)
                .goToCreateQuestion();
        step("Проверить поля формы", () ->
                createQuestion
                        .checkFieldsVisible(true, "Категория вопроса", "Текст вопроса",
                                "Тип ответа", "Сортировка вопроса внутри типа")
                        .checkFieldsVisible(false, SKILL.getName())
                        .checkFieldsVisible(false, OPTION.getName())
                        .checkRequiredField(CATEGORY, true)
                        .checkRequiredField(TEXT, true)
                        .checkRequiredField(TYPE, true)
                        .checkRequiredField(SORTING, false)
                        .fillField(CATEGORY, "Оценка навыков")
                        .checkFieldsVisible(true, SKILL.getName()));
        step("Проверить добавление и заполнение вариантов ответа", () ->
                createQuestion
                        .fillField(TYPE, "Множественный выбор")
                        .checkFieldsVisible(true, OPTION.getName())
                        .fillField(TYPE, "Переключатель")
                        .checkFieldsVisible(true, OPTION.getName())
                        .fillField(TYPE, "Комбобокс")
                        .checkFieldsVisible(true, OPTION.getName())
                        .clickPlusForOptionInRow(1)
                        .checkCountOptionFields(2)
                        .clickPlusForOptionInRow(2)
                        .checkCountOptionFields(3)
                        .clickDeleteForOptionInRow(3)
                        .checkCountOptionFields(2)
                        .inputTextInOptionFieldWithNumber(1, "Согласен вчера")
                        .inputTextInOptionFieldWithNumber(2, "Готов заплатить за свою работу"));
        step("Заполнить оставшиеся поля", () ->
                createQuestion
                        .fillField(SKILL, skill)
                        .fillField(TEXT, "Работа за еду?")
                        .fillField(SORTING, "1")
                        .clickButton("Сохранить"));
        step("Проверить сохранение данных в форме просмотра", () -> {
            questionId = page(IrQuestionDetailViewPage.class)
                    .getIdFromOldUrl();
            page(IrQuestionDetailViewPage.class).checkField(CATEGORY, "Оценка навыков")
                    .checkField(SKILL, skill)
                    .checkField(TEXT, "Работа за еду?")
                    .checkField(TYPE, "Комбобокс")
                    .checkField(SORTING, "1")
                    .checkSavedAnswers("Согласен вчера", "Готов заплатить за свою работу")
                    .getIdFromOldUrl();
        });
    }

    @Test
    @AllureId("25502")
    @DisplayName("ТК2. Негативные проверки при создании вопросов для собеседования")
    public void negativeCheck() {
        openPage(user, IrQuestionsPage.class)
                .goToCreateQuestion()
                .clickButton("Сохранить")
                .checkHighlightingRequiredFields(CATEGORY)
                .checkHighlightingRequiredFields(TEXT)
                .checkHighlightingRequiredFields(TYPE)
                .fillField(CATEGORY, "Оценка навыков")
                .fillField(TYPE, "Множественный выбор")
                .clickButton("Сохранить")
                .checkHighlightingRequiredFields(SKILL)
                .checkHighlightingRequiredFields(OPTION);
    }
}