package ru.t1.consulting.talentforce.tests.ui.coordinations.requests.requestCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;
import ru.t1.consulting.talentforce.api.service.coordination.CoordinationApiManager;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationViewPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.CommentTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CoordinationScenarioManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Isolated
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Согласование заявок")
@DisplayName("Карточка просмотра заявки")
@Story("Вкладка \"Комментарии\"")
public class CommentTabTest extends BaseTest {

    private UserModel user;
    private UserModel recruiter;
    private String requestId;

    @BeforeEach
    public void createTD() {
        scenarioManager.inactiveMainCoordinationScenario(CoordinationScenarioManager.EntityType.REQUEST);
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);
        scenarioManager.createScenario("Автотестовый", user.getId(), recruiter);
        requestId = new CoordinationApiManager(user).createVacancyRequest(user, recruiter);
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
    @AllureId("28439")
    @DisplayName("Комментарии согласующих при принятии решений")
    public void coordinatorComment() {
        String comment = "Согласую автотест";
        String timeComment = openPage(recruiter, RequestViewPage.class, requestId)
                .clickApprove()
                .fillCommentAndClickButton(comment, "Согласовать");
        page(RequestViewPage.class)
                .goToTab(CoordinationViewPage.Tabs.COMMENTS)
                .getCommentTab()
                .checkLastComment(recruiter, false, comment, timeComment, false);
    }

    @Test
    @AllureId("28440")
    @DisplayName("Работа с комментариями на вкладке \"Комментарии\"")
    public void workWithComments() {
        CommentTab tab = openPage(recruiter, RequestViewPage.class, requestId)
                .goToTab(CoordinationViewPage.Tabs.COMMENTS)
                .getCommentTab();
        String date = MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM();
        tab.addComment("Recruiter comment", true)
                .checkLastComment(recruiter, true, "Recruiter comment", date)
                .editLastComment("New recruiter comment", false)
                .checkLastComment(recruiter, false, "New recruiter comment", date)
                .deleteLastComment()
                .checkExistComments(false);
    }
}
