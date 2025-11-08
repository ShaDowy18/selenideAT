package ru.t1.consulting.talentforce.tests.ui.homePage.widgetWebPage;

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
@TmsLink("HRCRM-9413")
@Priority(PriorityLevel.MEDIUM)
@Epic("Главная страница")
@Feature("Виджет \"Инструкция\"")
@DisplayName("Изменение виджета (заголовка и адреса веб-сайта)")
public class EditWidgetTest extends BaseTest {

    private UserModel user;

    @Step("Подготовка тестовых данных")
    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser();
        userManager.setRole(user, UiTestExtension.idRoleAutoRecruiter);
    }

    @Step("Удаление тестовых данных")
    @AfterEach
    public void afterEach() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("928")
    @Issue("HRCRM-11055") //Веб-страница. Обрабатываются не все спец.символы
    @DisplayName("ТК1. Изменение виджета (заголовка и адреса веб-сайта)")
    public void changeWidget() {
        String widgetName = "Тестовый виджет";
        String widgetURL = "https://talentforce.ru/";
        openPage(user, HomePage.class)
                .checkVisibleWidget("Инструкция")
                .gotoEditWebPage()
                .setValuesWebPage(widgetName, widgetURL)
                .clickSave()
                .checkWebPageFrame(widgetName, widgetURL);
    }
}