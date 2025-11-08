package ru.t1.consulting.talentforce.tests.ui.coordinations.module;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyRequestModel;
import ru.t1.consulting.talentforce.db.model.CoordinationModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.coordinations.CoordinationViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("svfedorov")
@TmsLink("HRCRM-13791")
@Epic("Согласование 3.0")
@Feature("Модуль Согласования")
@DisplayName("Карточка согласования")
public class CoordinationCardTest extends BaseTest {

    private UserModel user;
    private String requestID;
    private UserModel recruiter;

    @BeforeEach
    public void preparedTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        recruiter = userManager.createUser(idRoleAutoRecruiter);

        scenarioManager.createScenarioWithTwoStages("Автотестовый", user.getId(), recruiter);
        VacancyRequestModel vacancyRequestModel = vacancyRequestManager.generateTDForRequest();
        requestID = vacancyRequestManager.createRequestAndRelatedUsers(vacancyRequestModel, user);

    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        userManager.deleteUser(recruiter);
        vacancyRequestManager.deleteRequest(requestID);
    }


    @Test
    @AllureId("28540")
    @DisplayName("Форма просмотра карточки согласования")
    public void displayingCard() {
        CoordinationModel coordination = sql.getSQLCoordination().getCoordination(requestID);
        openPage(user, CoordinationViewPage.class, requestID)
                .checkHeader(coordination);
    }
}
