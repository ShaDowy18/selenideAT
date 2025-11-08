package ru.t1.consulting.talentforce.tests.ui.LKK.questionnaireSecurity;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.lkk.LKKLoginPage;
import ru.t1.consulting.talentforce.pages.lkk.LKKQuestionnairePage;
import ru.t1.consulting.talentforce.pages.lkk.LKKQuestionnairePage.FieldType;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.HashMap;
import java.util.List;

import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.BasePage.convertDate;
import static ru.t1.consulting.talentforce.pages.lkk.LKKQuestionnairePage.FieldType.*;


@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-9680")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("ЛКК")
@Feature("Анкета СБ")
@DisplayName("Негативные проверки")
@Story("Валидация обязательных полей")
public class NegativeCheckValidationRequiredFieldsTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String birthDate;
    private final List<String> personalData = List.of("Страна", "Населенный пункт", "Улица", "Дом",
            "Номер/почта/другой контакт", "Удобное время для связи");
    private final List<String> residence = List.of("Страна", "Почтовый индекс", "Регион", "Населенный пункт", "Улица, дом, квартира",
            "Опросник (файл с вопросами приложен в письме с ссылкой на данную анкету)");
    private final LKKQuestionnairePage questionnaire = new LKKQuestionnairePage();

    @BeforeEach
    @Step("Подготовка тестовых данных")
    void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        String pass = sql.getPasswordLKK(candidate.getId());

        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, CandidateManager.SelectionStage.SECURITY_SERVICE);
        birthDate = convertDate(String.valueOf(candidate.getBirth_date()), "yyyy-MM-dd", "dd.MM.yyyy");
        step("Авторизация в ЛКК", () -> {
            open(TestConfig.config.urlLkk());
            page(LKKLoginPage.class)
                    .inputLogin(candidate.getLogin())
                    .inputPassword(pass)
                    .clickLogIn();
        });
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("337")
    @DisplayName("ТК. Валидация обязательных полей")
    public void validationRequiredFields() {
        step("Проверить предзаполнение полей", () -> {
            questionnaire.checkCurrentPage("Личные данные")
                    .checkValueField("Фамилия", sql.getSQLCandidates().getCandidateByID(candidate.getId()).getLast_name())
                    .checkValueField("Имя", sql.getSQLCandidates().getCandidateByID(candidate.getId()).getFirst_name())
                    .checkValueField("Отчество", sql.getSQLCandidates().getCandidateByID(candidate.getId()).getMiddle_name())
                    .checkValueField("Дата рождения", birthDate)
                    .checkValueField("Гражданство", "RUSSIA")
                    .clickNext()
                    .checkCurrentPage("Личные данные")
                    .checkRequiredFieldHighLighting(createMap(personalData));
        });
        fillingRequiredFields(1);
        step("Проверка страницы \"Образование\"", () -> {
            questionnaire
                    .checkCurrentPage("Образование")
                    .clickNext();
        });
        step("Проверка страницы \"Опыт работы\"", () -> {
            questionnaire
                    .checkCurrentPage("Опыт работы")
                    .selectCheckbox("Нет опыта работы")
                    .clickNext();
        });
        step("Проверка страницы \"Научные труды\"", () -> {
            questionnaire
                    .checkCurrentPage("Научные труды")
                    .selectCheckbox("Нет научных достижений")
                    .clickNext();
        });
        step("Проверка страницы \"Знание программных продуктов, языков\"", () -> {
            questionnaire
                    .checkCurrentPage("Знание программных продуктов, языков")
                    .clickNext();
        });
        step("Проверка страницы \"Семья, место жительства\"", () -> {
            questionnaire
                    .checkCurrentPage("Семья, место жительства")
                    .clickSendQuestionnaire()
                    .checkRequiredFieldHighLighting(createMap(residence));
        });
        fillingRequiredFields(6);
        questionnaire.checkCurrentPage("Анкета отправлена");
    }

    @Step("Заполнение обязательных полей на странице")
    private void fillingRequiredFields(int pageNumber) {
        switch (pageNumber) {
            case 1 -> questionnaire
                    .inputValue("Страна", "Россия")
                    .inputValue("Населенный пункт", "Москва")
                    .inputValue("Улица", "Пушкина")
                    .inputValue("Дом", "Колотушкина")
                    .inputValue("Номер/почта/другой контакт", "+12345678901")
                    .inputValue("Удобное время для связи", "Всегда")
                    .clickNext();
            case 6 -> questionnaire
                    .inputValue("Страна", "Россия", 1)
                    .inputValue("Почтовый индекс", "777777", 1)
                    .inputValue("Регион", "Москва", 1)
                    .inputValue("Населенный пункт", "Москва", 1)
                    .inputValue("Улица, дом, квартира", "Пушкина, Колотушкина", 1)
                    .inputValue("Страна", "Россия", 2)
                    .inputValue("Почтовый индекс", "777777", 2)
                    .inputValue("Регион", "Москва", 2)
                    .inputValue("Населенный пункт", "Москва", 2)
                    .inputValue("Улица, дом, квартира", "Пушкина, Колотушкина", 2)
                    .uploadDocument("src/test/resources/file/test_document.docx")
                    .clickSendQuestionnaire();
        }
    }


    /**
     * Создаем HashMap (тип поля, название поля)
     */
    private HashMap<String, FieldType> createMap(List<String> list) {
        HashMap<String, FieldType> map = new HashMap<>(list.size());
        for (String str : list) {
            FieldType fieldType = TEXT_VALUE;
            if (str.contains("Дата") || str.contains("периода")) fieldType = DATE;
            if (str.equals("Название учебного заведения")) fieldType = TEXTAREA;
            if (str.contains("Опросник")) fieldType = DOCUMENT;
            map.put(str, fieldType);
        }
        return map;
    }
}
