package ru.t1.consulting.talentforce.tests.ui.homePage;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission;
import ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.ReportModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.reportsModule.ReportsDetailViewPage;
import ru.t1.consulting.talentforce.pages.users.UsersViewPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.codeborne.selenide.Selenide.switchTo;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.HomePage.BlockNames.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.Module.*;

@Ui
@Owner("apavlovichev")
@TmsLink("HRCRM-9619")
@Priority(PriorityLevel.MEDIUM)
@Epic("Главная страница")
@Feature("Виджет \"Последние действия\"")
@DisplayName("Виджет \"Последние действия\"")
public class LastActionsWidgetTest extends BaseTest {

    private UserModel admin;
    private UserModel user;
    private String roleId;
    private List<CandidateModel> candidateList;
    private List<VacancyModel> vacancyList;
    private Set<ReportModel> reportList;

    @BeforeEach
    public void prepareTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser();
        roleId = userManager.createRole("Тест. Проверка скрытие разделов");
        new Role(admin).editRole(roleId);
        userManager.setRole(user, roleId);

        vacancyList = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            VacancyModel vacancy = vacancyManager.createVacancy();
            vacancyList.add(vacancy);
        }
        for (VacancyModel vacancy : vacancyList) {
            sql.addTracker(user.getId(), VACANCY, vacancy.getId(),
                    vacancy.getName(), vacancy.getDate_modified().toLocalDateTime());
        }
        candidateList = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            CandidateModel candidate = candidateManager.createCandidate();
            candidateList.add(candidate);
        }
        for (int i = 0; i < candidateList.size(); i++) {
            if (i == 4) {
                sql.addTracker(user.getId(), CANDIDATES, candidateList.get(i).getId(), "",
                        candidateList.get(i).getDate_modified().toLocalDateTime());
            } else
                sql.addTracker(user.getId(), CANDIDATES, candidateList.get(i).getId(),
                        candidateList.get(i).getName(), candidateList.get(i).getDate_modified().toLocalDateTime());
        }
        reportList = new HashSet<>();
        for (int i = 0; i < 5; i++) {
            reportList.add(sql.getCustomReport(i));
        }
        int index = 0;
        for (ReportModel report : reportList) {
            if (report != null) {
                sql.addTracker(user.getId(), REPORTS, report.getId(), report.getName(),
                        LocalDateTime.now().minusHours(3).plusSeconds(index));
                index++;
            }
        }
    }

    @AfterEach
    public void afterEach() {
        userManager.deleteRole(roleId);
        userManager.deleteUser(admin);
        userManager.deleteUser(user);
        for (CandidateModel candidate : candidateList) {
            candidateManager.deleteCandidate(candidate);
        }
        for (VacancyModel vacancy : vacancyList) {
            vacancyManager.deleteVacancy(vacancy);
        }
    }

    @Test
    @AllureId("907")
    @DisplayName("ТК1. Скрытие разделов при блокировке доступа")
    public void checkHidingPartitionsWhenAccessBlocking() {
        step("Подготовка ТД", () -> {
            EditRoleRequestModel recruiter = EditRoleRequestModel.builder()
                    .record(roleId)
                    .returnRecord(roleId)
                    .hrpacVacancyPermission(GlobalRolePermissions.BLOCKED.getValue())
                    .hrpacCandidatesDetail(CommonRolePermission.NOT.getValue())
                    .build();
            new Role(admin).editRole(roleId, recruiter);
        });
        HomePage homePage = openPage(user, HomePage.class)
                .checkVisibleBlockOnLastActionsWidget("Отчёты", true)
                .checkVisibleBlockOnLastActionsWidget("Кандидаты", false)
                .checkVisibleBlockOnLastActionsWidget("Вакансии", false);
        for (int i = 0; i < reportList.size() - 1; i++) {
            if (reportList.stream().toList().get(i) != null)
                homePage.checkRecordsBlockOnLastActionsWidget(LAST_ACTION_REPORTS, reportList.stream().toList().get(i).getName(),
                        sql.getDateModifiedTracker(reportList.stream().toList().get(i).getName(), user.getId()).plusHours(3),
                        (reportList.size() - 1) - i);
        }
    }


    @Test
    @AllureId("909")
    @DisplayName("ТК2. Отображение информации на виджете")
    public void displayingInformationOnWidget() {
        openPage(user, UsersViewPage.class, user.getId());
        HomePage homePage = openPage(HomePage.class);
        step("Проверка информации на виджете \"Последние действия\"", () -> {
            homePage
                    .checkTableLastActionsWidget()
                    .checkPositionBlockOnLastActionsWidget(1, "Отчёты")
                    .checkPositionBlockOnLastActionsWidget(2, "Кандидаты")
                    .checkPositionBlockOnLastActionsWidget(3, "Вакансии")
                    .checkCountRecordsBlockOnLastActionsWidget(LAST_ACTION_CANDIDATES, 5)
                    .checkCountRecordsBlockOnLastActionsWidget(LAST_ACTION_VACANCY, 5)
                    .checkCountRecordsBlockOnLastActionsWidget(LAST_ACTION_REPORTS, 5);
            for (int i = 0; i < candidateList.size() - 1; i++) {
                homePage.checkRecordsBlockOnLastActionsWidget(LAST_ACTION_CANDIDATES, candidateList.get(i).getName(),
                        candidateList.get(i).getDate_modified().toLocalDateTime().plusHours(3), (candidateList.size() - 1) - i);
            }
            for (int i = 0; i < vacancyList.size() - 1; i++) {
                homePage.checkRecordsBlockOnLastActionsWidget(LAST_ACTION_VACANCY, vacancyList.get(i).getName(),
                        vacancyList.get(i).getDate_modified().toLocalDateTime().plusHours(3), (vacancyList.size() - 1) - i);
            }
            int index = 0;
            for (ReportModel report : reportList) {
                if (report != null) {
                    LocalDateTime dateModified = sql.getDateLastAction(report.getName(), user.getId()).plusHours(3);
                    homePage.checkRecordsBlockOnLastActionsWidget(LAST_ACTION_REPORTS, report.getName(),
                            dateModified, (reportList.size() - 1) - index);
                    index++;
                }
            }

        });
        step("Переход к карточке кандидата", () -> {
            CandidateViewPage candidatesDetailViewPage = homePage
                    .clickSomeoneRecordOnLastActionsWidget(LAST_ACTION_CANDIDATES, 1, CandidateViewPage.class);
            candidatesDetailViewPage.checkCandidateFio(candidateList.get(3).getName());
            Selenide.closeWindow();
            switchTo().window(0);
            openPage(HomePage.class)
                    .checkRecordsBlockOnLastActionsWidget(LAST_ACTION_CANDIDATES, candidateList.get(3).getName(),
                            sql.getDateModifiedTracker(candidateList.get(3).getName(), user.getId()).plusHours(3), 0);
        });
        step("Переход к карточке вакансии", () -> {
            VacancyViewPage vacancyDetailViewPage = homePage
                    .clickSomeoneRecordOnLastActionsWidget(LAST_ACTION_VACANCY, 1, VacancyViewPage.class);
            vacancyDetailViewPage.checkNameVacancy(vacancyList.get(3).getName());
            Selenide.closeWindow();
            switchTo().window(0);
            openPage(HomePage.class)
                    .checkPositionBlockOnLastActionsWidget(1, "Вакансии")
                    .checkPositionBlockOnLastActionsWidget(2, "Кандидаты")
                    .checkPositionBlockOnLastActionsWidget(3, "Отчёты")
                    .checkRecordsBlockOnLastActionsWidget(LAST_ACTION_CANDIDATES, candidateList.get(3).getName(),
                            sql.getDateModifiedTracker(vacancyList.get(3).getName(), user.getId()).plusHours(3), 0);
        });
        step("Переход к отчету", () -> {
            ReportsDetailViewPage reportsDetailViewPage = homePage
                    .clickSomeoneRecordOnLastActionsWidget(LAST_ACTION_REPORTS, 1, ReportsDetailViewPage.class);
            reportsDetailViewPage
                    .checkFiltersBlock();
            Selenide.closeWindow();
            switchTo().window(0);
            openPage(HomePage.class)
                    .checkPositionBlockOnLastActionsWidget(1, "Отчёты")
                    .checkPositionBlockOnLastActionsWidget(2, "Вакансии")
                    .checkPositionBlockOnLastActionsWidget(3, "Кандидаты")
                    .checkRecordsBlockOnLastActionsWidget(LAST_ACTION_CANDIDATES, candidateList.get(3).getName(),
                            sql.getDateModifiedTracker(reportList.stream().toList().get(3).getName(), user.getId()).plusHours(3), 0);
        });
    }

}
