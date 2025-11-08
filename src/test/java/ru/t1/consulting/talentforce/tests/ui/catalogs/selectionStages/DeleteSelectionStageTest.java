package ru.t1.consulting.talentforce.tests.ui.catalogs.selectionStages;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageDetailViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.ChecksTransferring.ALL_CHECKS;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.RequiredPosition.REQUIRED_BOTTOM;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.SelectionStageEvent.NULL;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.MEDIUM)
@Epic("Справочники")
@Feature("Этапы подбора")
@DisplayName("Удаление этапа подбора")
public class DeleteSelectionStageTest extends BaseTest {

    private final String stageName = "Автотестовый этап";
    private UserModel user;
    private String stageID;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        stageID = sql.getSQLSelectionStage().createSelectionStage(stageName, true, REQUIRED_BOTTOM, 78, true,
                true, ALL_CHECKS, "[{\"skip\":\"1\",\"actions\":\"HRPAC_EVENT\"}]", NULL);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        sql.deleteStage(stageName);
    }

    @Test
    @AllureId("25105")
    @DisplayName("ТК. Удаления этапа подбора")
    public void deleteSelectionStage() {
        openPage(user, SelectionStageDetailViewPage.class, stageID)
                .deleteStage()
                .checkCreateButton();
        openPage(SelectionStageDetailViewPage.class, stageID)
                .checkMessageAboutErrorReceivingRecord();
    }
}
