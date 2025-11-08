package ru.t1.consulting.talentforce.tests.ui.coordinations.requests;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.schema.coordination.request.VacancyRequestModel;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.RequestEditPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyTemplateListViewPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Карточка просмотра заявки")
@Story("Дополнительные действия с заявкой")
public class RequestAdditionalActionsTest extends BaseTest {

    private UserModel user;
    private UserModel recruiter;
    private String requestId;
    private VacancyRequestModel vacancyRequest;

    @BeforeEach
    public void createTD() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        scenarioManager.createScenario("Автотестовый", user.getId(), recruiter);
        vacancyRequest = new CoordinationApiManager().generateTDForRequest(user, recruiter);
        requestId = new CoordinationApiManager(user).createVacancyRequest(vacancyRequest);
        new CoordinationApiManager(user).sendCoordination(requestId);
    }

    @AfterEach
    public void clean() {
        scenarioManager.activeMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        sql.getSQLCoordination().deleteRequest(requestId);
    }

    @Test
    @AllureId("28443")
    @DisplayName("Дублирование заявки на вакансию")
    public void requestDuplication() {
        openPage(user, RequestViewPage.class, requestId)
                .actionVacancy(VacancyViewPage.AdditionalAction.DUPLICATE);
        String salaryMax = (vacancyRequest.getSalaryMax().length() > 3)
                ? vacancyRequest.getSalaryMax().charAt(0) + " " + vacancyRequest.getSalaryMax().substring(vacancyRequest.getSalaryMax().length() - 3)
                : vacancyRequest.getSalaryMax();
        page(RequestEditPage.class)
                .checkBreadCrumbs("Редактирование")
                .checkField(TEMPLATE, null)
                .checkField(TITLE, vacancyRequest.getNameId())
                .checkField(BUSINESS_UNIT, vacancyRequest.getBusinessUnitId())
                .checkField(DEPARTMENT, vacancyRequest.getDepartmentId())
                .checkField(REASON, vacancyRequest.getReasonForOpening())
                .checkField(LOCATION, vacancyRequest.getLocation())
                .checkField(PROJECT, vacancyRequest.getProject())
                .checkField(GRADE, "Стажёр")
                .checkField(SALARY_MIN, vacancyRequest.getSalaryMin())
                .checkField(SALARY_MAX, salaryMax)
                .checkField(EXPERIENCE_FROM, vacancyRequest.getJobExperienceFrom())
                .checkField(EXPERIENCE_TO, vacancyRequest.getJobExperienceTo())
                .checkField(BONUS_VALUE, vacancyRequest.getFrequency())
                .checkField(DEMANDS, vacancyRequest.getDemands())
                .checkField(RESPONSIBILITIES, vacancyRequest.getDescription())
                .checkField(DIRECTOR, vacancyRequest.getDirectorName())
                .checkField(PROJECT_DIRECTOR, vacancyRequest.getProjectDirectorName())
                .checkField(RECRUITER, recruiter.getLast_name() + " " + recruiter.getFirst_name())
                .checkField(LINE_MANAGER, vacancyRequest.getLineManagerName())
                .checkField(STAGE_TEMPLATE, vacancyRequest.getStageTemplatesName())
                .clickFurther()
                .clickButton("Отправить на согласование", RequestViewPage.class)
                .checkStatusCoordination("На согласовании");
    }

    @Test
    @AllureId("28444")
    @DisplayName("Сохранение как шаблон заявки на вакансию")
    public void savingTemplate() {
        openPage(user, RequestViewPage.class, requestId)
                .actionVacancy(VacancyViewPage.AdditionalAction.SAVE_AS_TEMPLATE);
        String salaryMax = (vacancyRequest.getSalaryMax().length() > 3)
                ? vacancyRequest.getSalaryMax().charAt(0) + " " + vacancyRequest.getSalaryMax().substring(vacancyRequest.getSalaryMax().length() - 3)
                : vacancyRequest.getSalaryMax();
        page(RequestEditPage.class)
                .checkField(TEMPLATE, null)
                .checkField(TITLE, vacancyRequest.getNameId())
                .checkField(BUSINESS_UNIT, vacancyRequest.getBusinessUnitId())
                .checkField(DEPARTMENT, vacancyRequest.getDepartmentId())
                .checkField(REASON, vacancyRequest.getReasonForOpening())
                .checkField(LOCATION, vacancyRequest.getLocation())
                .checkField(PROJECT, vacancyRequest.getProject())
                .checkField(GRADE, "Стажёр")
                .checkField(SALARY_MIN, vacancyRequest.getSalaryMin())
                .checkField(SALARY_MAX, salaryMax)
                .checkField(EXPERIENCE_FROM, vacancyRequest.getJobExperienceFrom())
                .checkField(EXPERIENCE_TO, vacancyRequest.getJobExperienceTo())
                .checkField(BONUS_VALUE, vacancyRequest.getFrequency())
                .checkField(DEMANDS, vacancyRequest.getDemands())
                .checkField(RESPONSIBILITIES, vacancyRequest.getDescription())
                .checkField(DIRECTOR, vacancyRequest.getDirectorName())
                .checkField(PROJECT_DIRECTOR, vacancyRequest.getProjectDirectorName())
                .checkField(RECRUITER, recruiter.getLast_name() + " " + recruiter.getFirst_name())
                .checkField(LINE_MANAGER, vacancyRequest.getLineManagerName())
                .checkField(STAGE_TEMPLATE, vacancyRequest.getStageTemplatesName())
                .fillField(TEMPLATE_TITLE, "Автотестовый шаблон " + vacancyRequest.getNameId())
                .clickSave();
        page(VacancyTemplateListViewPage.class)
                .getTable()
                .checkRecord("Автотестовый шаблон " + vacancyRequest.getNameId(), true);
    }
}
