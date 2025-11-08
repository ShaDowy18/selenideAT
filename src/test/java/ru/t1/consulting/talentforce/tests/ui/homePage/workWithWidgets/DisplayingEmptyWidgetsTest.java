package ru.t1.consulting.talentforce.tests.ui.homePage.workWithWidgets;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("apavlovichev")
@TmsLink("HRCRM-9414")
@Priority(PriorityLevel.MEDIUM)
@Epic("Главная страница")
@Feature("Работа с виджетами")
@DisplayName("Отображение пустого состояния на виджетах")
public class DisplayingEmptyWidgetsTest extends BaseTest {

    private UserModel user;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void deleteUser() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("911")
    @DisplayName("ТК. Отображение пустого состояния на виджетах")
    public void checkCollapseAndExpandWidgets() {
        openPage(user, HomePage.class)
                .gotoEditWebPage()
                .clearValuesWebPage()
                .clickSave()
                .checkVisibleWidget("Последние действия", true)
                .checkEmptyLastActionsWidget()
                .checkVisibleWidget("Сохраненные шаблоны фильтров", true)
                .checkEmptySavedFiltersWidget()
                .checkVisibleWidget("Веб-страница", true)
                .checkEmptyWebPageWidget();
    }
}

