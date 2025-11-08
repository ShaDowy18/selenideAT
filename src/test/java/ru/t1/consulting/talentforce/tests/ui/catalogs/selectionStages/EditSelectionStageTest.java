package ru.t1.consulting.talentforce.tests.ui.catalogs.selectionStages;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Stages;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageDetailViewPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage.Actions.SEND_EMAIL;
import static ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage.CheckBox.ATTACH_TO_VACANCY;
import static ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage.CheckBox.MASS_TRANSFER;
import static ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage.StageFormField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.ChecksTransferring.ALL_CHECKS;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.RequiredPosition.REQUIRED_BOTTOM;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.SelectionStageEvent.NULL;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.adminAT;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.MEDIUM)
@Epic("Справочники")
@Feature("Этапы подбора")
@DisplayName("Редактирование этапа подбора")
public class EditSelectionStageTest extends BaseTest {

    private final String stageName = "Автотестовый этап";
    private UserModel user;
    private String stageID;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        new Stages(adminAT).saveSelectionStage(stageName, true, REQUIRED_BOTTOM, ALL_CHECKS, 78,
                true, true, NULL);
        stageID = sql.getSQLSelectionStage().getStageIdByName(stageName);
    }

    @AfterEach
    public void deleteTD() {
        new Stages(adminAT).deleteSelectionStage(stageID);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("366")
    @DisplayName("ТК1. Редактирование этапа подбора")
    public void editSelectionStage() {
        String newStageName = "Автотестовый измененный";
        openPage(user, SelectionStageDetailViewPage.class, stageID)
                .checkField(NAME, stageName)
                .goToEditStage()
                .fillField(NAME, newStageName)
                .fillField(REQUIRED_STAGE, "Нет")
                .fillField(ORDERED, "Сверху")
                .fillItemNumber(20)
                .setCheckbox(MASS_TRANSFER, false)
                .setCheckbox(ATTACH_TO_VACANCY, false)
                .fillAction(1, SEND_EMAIL, false)
                .clickSave()
                .checkField(NAME, newStageName)
                .checkField(ITEM_NUMBER, "201")
                .goToEditStage()
                .checkAction(1, SEND_EMAIL, false)
                .checkCheckbox(MASS_TRANSFER, false)
                .checkCheckbox(ATTACH_TO_VACANCY, false);
    }

    @Test
    @AllureId("25113")
    @DisplayName("ТК2. Редактирование этапа (удаление необязательных значений)")
    public void deleteValuesOfSelectionStage() {
        openPage(user, SelectionStageEditViewPage.class, stageID)
                .deleteAction(1)
                .checkCountOfActions(0)
                .cleanField(CHECKS)
                .setCheckbox(MASS_TRANSFER, false)
                .setCheckbox(ATTACH_TO_VACANCY, false)
                .clickSave()
                .goToEditStage()
                .checkCheckbox(MASS_TRANSFER, false)
                .checkCheckbox(ATTACH_TO_VACANCY, false)
                .checkEmptyField(CHECKS);
    }

}
