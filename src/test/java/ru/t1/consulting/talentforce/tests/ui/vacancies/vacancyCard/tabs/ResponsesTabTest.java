package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.tabs;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateApiManager;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.ResponseModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.CandidateRespondsPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.table.ResponseTable;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.CandidatesListTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.ResponsesTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.SQL.SQLVacancies;
import ru.t1.consulting.talentforce.testdata.entitiesManager.ResponseManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.LinkedList;
import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("apavlovichev")
@TmsLink("HRCRM-19987")
@Priority(PriorityLevel.MEDIUM)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Вкладки")
@Story("Вкладка \"Отклики\"")
public class ResponsesTabTest extends BaseTest {
    private VacancyModel vacancy;
    private CandidateModel candidate;
    private ResponseModel hh;
    private ResponseModel avito;
    private ResponseModel superJob;
    private ResponseModel rabotaru;
    private ResponseModel api;
    private ResponseModel selfResponse;
    private ResponseModel careerPage;
    private ResponseModel referal;
    private UserModel user;
    private ResponsesTab responsesTab;
    private VacancyViewPage vacancyPage;
    private CandidatesListTab candidatesListTab;
    private final List<String> responseTableColumns = new LinkedList<>(List.of("Полное имя", "Статус отклика", "Возраст", "Желаемая должность",
            "Источник", "Дата создания"));
    private String countNewResponse;
    private String originalWindow;


    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        hh = responseManager
                .createNewResponse(user.getId(), vacancy.getId(), ResponseManager.Source.HH.getValue(), ResponseManager.getCandidateDataFromJson("HHCandidateData.json"), ResponseManager.Source.HH.getId());
        avito = responseManager
                .createNewResponse(user.getId(), vacancy.getId(), ResponseManager.Source.AVITO.getValue(), ResponseManager.getCandidateDataFromJson("AvitoCandidateData.json"), ResponseManager.Source.AVITO.getId());
        superJob = responseManager
                .createNewResponse(user.getId(), vacancy.getId(), ResponseManager.Source.SUPERJOB.getValue(), ResponseManager.getCandidateDataFromJson("SuperJobCandidateData.json"), ResponseManager.Source.SUPERJOB.getId());
        rabotaru = responseManager
                .createNewResponse(user.getId(), vacancy.getId(), ResponseManager.Source.RABOTARU.getValue(), ResponseManager.getCandidateDataFromJson("RabotaruCandidateData.json"), ResponseManager.Source.RABOTARU.getId());
        api = responseManager
                .createNewResponse(user.getId(), vacancy.getId(), ResponseManager.Source.API.getValue(), null, ResponseManager.Source.API.getId());
        selfResponse = responseManager
                .createNewResponse(user.getId(), vacancy.getId(), ResponseManager.Source.SELF_RESPONSE.getValue(), null, ResponseManager.Source.SELF_RESPONSE.getId());
        careerPage = responseManager
                .createNewResponse(user.getId(), vacancy.getId(), ResponseManager.Source.CAREER_PAGE.getValue(), null, ResponseManager.Source.CAREER_PAGE.getId());
        referal = responseManager
                .createNewResponse(user.getId(), vacancy.getId(), ResponseManager.Source.REFERAL.getValue(), null, ResponseManager.Source.REFERAL.getId());
        responseManager.setResponseStatus(avito.getId(), ResponseManager.ResponseStatus.ADDED);
        responseManager.setResponseStatus(careerPage.getId(), ResponseManager.ResponseStatus.REJECTION);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        new CandidateApiManager().deleteCandidate(user, candidate.getId());
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        responseManager.deleteResponse(hh);
        responseManager.deleteResponse(avito);
        responseManager.deleteResponse(superJob);
        responseManager.deleteResponse(rabotaru);
        responseManager.deleteResponse(api);
        responseManager.deleteResponse(selfResponse);
        responseManager.deleteResponse(careerPage);
        responseManager.deleteResponse(referal);
    }

    @Test
    @AllureId("28643")
    @DisplayName("ТК1. Отображение информации в сабпанели Отклики")
    public void checkResponsesTab() {
        step("Подготовка ТД. Получение списка новых откликов вакансии", () -> {
            countNewResponse = String.valueOf(sql.getSQLVacancies().getListVacancyResponses(SQLVacancies.ResponseStatus.NEW.getValue(), vacancy.getId()));
            responsesTab = openPage(user, VacancyViewPage.class, vacancy.getId())
                    .goToTab(ResponsesTab.class);
        });
        step("Проверка отображения информации на списке откликов", () -> {
            responsesTab.checkNewResponseCount(countNewResponse)
                    .checkQuickSearchField(true)
                    .checkShowNewResponseSwitcher(true)
                    .checkFilterIcon(true)
                    .checkSortingIcon(true)
                    .checkResponseTable(true);
        });
        step("Проверка отображения столбцов таблицы откликов и пиктограммы настройки отображения", () -> {
            responsesTab.getResponseTable()
                    .checkHeadings(responseTableColumns)
                    .checkClickableSettingColumnsButton(true);
        });
        step("Проверка отображения значений в столбцах таблицы откликов", () -> {
            responsesTab.getResponseTable()
                    .checkFieldValue(hh, ResponseTable.ResponseTableColumns.FULL_NAME, hh.getName(), true)
                    .checkFieldValue(hh, ResponseTable.ResponseTableColumns.RESPONSE_STATUS, "Новый", true)
                    .checkFieldValue(hh, ResponseTable.ResponseTableColumns.AGE, "36", true)
                    .checkFieldValue(hh, ResponseTable.ResponseTableColumns.DESIRABLE_POSITION, "Автоматизатор", true)
                    .checkFieldValue(hh, ResponseTable.ResponseTableColumns.SOURCE, "HeadHunter", true)
                    .checkFieldValue(hh, ResponseTable.ResponseTableColumns.DATE_CREATED, MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM(hh.getDate_entered()), true)
                    .checkFieldValue(avito, ResponseTable.ResponseTableColumns.FULL_NAME, avito.getName(), true)
                    .checkFieldValue(avito, ResponseTable.ResponseTableColumns.RESPONSE_STATUS, "Добавлен", true)
                    .checkFieldValue(avito, ResponseTable.ResponseTableColumns.AGE, "", false)
                    .checkFieldValue(avito, ResponseTable.ResponseTableColumns.DESIRABLE_POSITION, "Ведущий специалист по тестированию", true)
                    .checkFieldValue(avito, ResponseTable.ResponseTableColumns.SOURCE, "Avito", true)
                    .checkFieldValue(superJob, ResponseTable.ResponseTableColumns.FULL_NAME, superJob.getName(), true)
                    .checkFieldValue(superJob, ResponseTable.ResponseTableColumns.SOURCE, "Superjob", true)
                    .checkFieldValue(rabotaru, ResponseTable.ResponseTableColumns.FULL_NAME, rabotaru.getName(), true)
                    .checkFieldValue(rabotaru, ResponseTable.ResponseTableColumns.SOURCE, "Работа.ру", true)
                    .checkFieldValue(api, ResponseTable.ResponseTableColumns.FULL_NAME, api.getName(), true)
                    .checkFieldValue(api, ResponseTable.ResponseTableColumns.AGE, "", false)
                    .checkFieldValue(api, ResponseTable.ResponseTableColumns.DESIRABLE_POSITION, "", false)
                    .checkFieldValue(api, ResponseTable.ResponseTableColumns.SOURCE, "API", true)
                    .checkFieldValue(selfResponse, ResponseTable.ResponseTableColumns.FULL_NAME, selfResponse.getName(), true)
                    .checkFieldValue(selfResponse, ResponseTable.ResponseTableColumns.SOURCE, "Ручной отклик", true)
                    .checkFieldValue(careerPage, ResponseTable.ResponseTableColumns.FULL_NAME, careerPage.getName(), true)
                    .checkFieldValue(careerPage, ResponseTable.ResponseTableColumns.RESPONSE_STATUS, "Отказ", true)
                    .checkFieldValue(careerPage, ResponseTable.ResponseTableColumns.SOURCE, "Карьерная страница", true)
                    .checkFieldValue(referal, ResponseTable.ResponseTableColumns.FULL_NAME, referal.getName(), true)
                    .checkFieldValue(referal, ResponseTable.ResponseTableColumns.SOURCE, "Реферальная программа", true);
        });
    }

    @Test
    @AllureId("29217")
    @DisplayName("ТК2. Свитчер \"Показать новые\"")
    public void checkShowNewResponseSwitcher() {
        step("Подготовка ТД. Получение списка новых откликов вакансии", () -> {
            countNewResponse = String.valueOf(sql.getSQLVacancies().getListVacancyResponses(SQLVacancies.ResponseStatus.NEW.getValue(), vacancy.getId()));
            responsesTab = openPage(user, VacancyViewPage.class, vacancy.getId())
                    .goToTab(ResponsesTab.class);
        });
        step("Проверка отображения всех откликов до активации свитчера", () -> {
            responsesTab.checkNewResponseCount(countNewResponse)
                    .checkShowNewResponseSwitcher(true)
                    .checkShowActiveNewResponseSwitcher(false)
                    .getResponseTable()
                    .checkResponseCount(8)
                    .checkRowResponseExists(hh.getName(), "Новый", "HeadHunter")
                    .checkRowResponseExists(avito.getName(), "Добавлен", "Avito")
                    .checkRowResponseExists(careerPage.getName(), "Отказ", "Карьерная страница");
        });
        step("Проверка отображения только новых откликов после активации свитчера", () -> {
            responsesTab.clickNewResponseSwitcher()
                    .checkShowActiveNewResponseSwitcher(true)
                    .checkNewResponseCount(countNewResponse)
                    .getResponseTable()
                    .checkResponseCount(6)
                    .checkRowResponseExists(hh.getName(), "Новый", "HeadHunter")
                    .checkRowResponseNotExists(avito.getName(), "Добавлен", "Avito")
                    .checkRowResponseNotExists(careerPage.getName(), "Отказ", "Карьерная страница");
        });
    }

    @Test
    @AllureId("29220")
    @DisplayName("ТК3. Отображение счетчика при принятии решения по отклику")
    public void checkResponseCountAfterSolution() {
        step("Подготовка ТД. Удаление лишних ТД и получение списка новых откликов вакансии", () -> {
            responseManager.deleteResponse(avito);
            responseManager.deleteResponse(superJob);
            responseManager.deleteResponse(hh);
            responseManager.deleteResponse(rabotaru);
            responseManager.deleteResponse(selfResponse);
            responseManager.deleteResponse(referal);
            responseManager.setResponseStatus(careerPage.getId(), ResponseManager.ResponseStatus.NEW);
            countNewResponse = String.valueOf(sql.getSQLVacancies().getListVacancyResponses(SQLVacancies.ResponseStatus.NEW.getValue(), vacancy.getId()));
            responsesTab = openPage(user, VacancyViewPage.class, vacancy.getId())
                    .goToTab(ResponsesTab.class);
            originalWindow = WebDriverRunner.getWebDriver().getWindowHandle();
        });
        step("Проверка кол-ва откликов до решения по отклику. Принятие отклика", () -> {
            responsesTab.checkNewResponseCount(countNewResponse)
                    .getResponseTable()
                    .clickRow(careerPage.getName(), CandidateRespondsPage.class)
                    .checkName(careerPage.getName())
                    .responseSolution(CandidateRespondsPage.SolutionButton.AGREE, CandidateViewPage.class);
            Selenide.switchTo().window(1);
            page(CandidateViewPage.class).checkCandidateFio(careerPage.getName());
            Selenide.closeWindow();
            Selenide.switchTo().window(originalWindow);
            Selenide.refresh();
            vacancyPage = page(VacancyViewPage.class);
        });
        step("Проверка кол-ва откликов после принятия. Отказ по отклику", () -> {
            countNewResponse = String.valueOf(sql.getSQLVacancies().getListVacancyResponses(SQLVacancies.ResponseStatus.NEW.getValue(), vacancy.getId()));
            responsesTab = vacancyPage.goToTab(ResponsesTab.class)
                    .checkNewResponseCount(countNewResponse)
                    .getResponseTable()
                    .clickRow(api.getName(), CandidateRespondsPage.class)
                    .checkName(api.getName())
                    .responseSolution(CandidateRespondsPage.SolutionButton.REJECT, ResponsesTab.class); // РЕАЛИЗОВАНО НЕ ЧЕРЕЗ НОВЫЙ ФУНКЦИОНАЛ RegularButton
            Selenide.refresh();
            vacancyPage = page(VacancyViewPage.class);
        });
        step("Проверка отображения кол-ва откликов после отказа", () -> {
            Selenide.sleep(2000);
            countNewResponse = String.valueOf(sql.getSQLVacancies().getListVacancyResponses(SQLVacancies.ResponseStatus.NEW.getValue(), vacancy.getId()));
            responsesTab = vacancyPage.goToTab(ResponsesTab.class)
                    .checkNewResponseCount(countNewResponse);
            ResponseTable responseTable = responsesTab.getResponseTable()
                    .checkRowResponseExists(careerPage.getName(), "Добавлен", "Карьерная страница")
                    .checkRowResponseExists(api.getName(), "Отказ", "API");
        });
    }
}