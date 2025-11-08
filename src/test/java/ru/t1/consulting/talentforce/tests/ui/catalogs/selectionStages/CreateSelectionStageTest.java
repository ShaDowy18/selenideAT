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
import ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageListPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage.Actions.FILL_EMAIL;
import static ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage.Actions.MAKE_MEETING;
import static ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage.CheckBox.ATTACH_TO_VACANCY;
import static ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage.CheckBox.MASS_TRANSFER;
import static ru.t1.consulting.talentforce.pages.administrationPanel.References.selectionStages.SelectionStageEditViewPage.StageFormField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@Priority(PriorityLevel.MEDIUM)
@Epic("Справочники")
@Feature("Этапы подбора")
@DisplayName("Создание этапа подбора")
public class CreateSelectionStageTest extends BaseTest {

    private final String stageName = "Автотестовый этап";
    private UserModel user;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        sql.deleteStage(stageName);
    }

    @Test
    @AllureId("993")
    @DisplayName("ТК1. Проверка создания этапа подбора (обязательные поля)")
    public void checkCreateNewSelectionStep() {
        openPage(user, SelectionStageListPage.class)
                .goToCreate()
                .fillField(NAME, stageName)
                .fillField(REQUIRED_STAGE, "Нет")
                .clickSave()
                .checkField(NAME, stageName);
    }

    @Test
    @AllureId("25158")
    @DisplayName("ТК2. Негативные проверки Создания этапа подбора")
    public void negativeCheckCreateNewSelectionStep() {
        openPage(user, SelectionStageListPage.class)
                .goToCreate()
                .clickButton("Сохранить");
        page(SelectionStageEditViewPage.class)
                .checkValidationOfFields();
    }

    @Test
    @AllureId("25162")
    @DisplayName("ТК3. Работа с Действиями при переводе на этап")
    public void checkAddingActionOnStage() {
        openPage(user, SelectionStageListPage.class)
                .goToCreate()
                .checkAddActionBlock()
                .clickAddAction()
                .checkCountOfActions(1)
                .fillAction(1, MAKE_MEETING, true)
                .clickAddAction()
                .checkCountOfActions(2)
                .fillAction(2, FILL_EMAIL, false)
                .deleteAction(2)
                .checkCountOfActions(1);
    }

    @Test
    @AllureId("25164")
    @DisplayName("ТК4. Создание этапа со всеми заполненными полями")
    public void CreatingStageWithAllFieldsFilledIn() {
        openPage(user, SelectionStageListPage.class)
                .goToCreate()
                .fillField(NAME, stageName)
                .fillField(REQUIRED_STAGE, "Да")
                .fillField(ORDERED, "Снизу")
                .fillField(STATUS, "Отклонено", "Одобрено")
                .fillField(CHECKS, "Наличие почты у кандидата", "Наличиие настроенной исходящей почты пользователя")
                .fillItemNumber(78)
                .setCheckbox(ATTACH_TO_VACANCY, true)
                .setCheckbox(MASS_TRANSFER, true)
                .clickAddAction()
                .fillAction(1, MAKE_MEETING, true)
                .clickSave()
                .checkField(NAME, stageName)
                .checkField(ITEM_NUMBER, "78");
        refreshPage();
        page(SelectionStageDetailViewPage.class)
                .checkField(STATUS, "Одобрено", "Отклонено");
    }
}
