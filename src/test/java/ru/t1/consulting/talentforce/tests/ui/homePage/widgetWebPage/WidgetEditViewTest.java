package ru.t1.consulting.talentforce.tests.ui.homePage.widgetWebPage;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.dashboard.WidgetEditViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("apavlovichev")
@TmsLink("HRCRM-9413")
@Priority(PriorityLevel.MEDIUM)
@Epic("Главная страница")
@Feature("Виджет \"Веб-страница\"")
@DisplayName("Форма редактирования")
public class WidgetEditViewTest extends BaseTest {

    private UserModel user;

    @Step("Подготовка тестовых данных")
    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @Step("Удаление тестовых данных")
    @AfterEach
    public void afterEach() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("927")
    @DisplayName("ТК1. Форма редактирования")
    public void changeWidget() {
        openPage(user, HomePage.class)
                .gotoEditWebPage()
                .checkEditWebPage()
                .clearValuesWebPage()
                .checkPlaceholderByWebPageEditView()
                .setValuesWebPage("Тестовый виджет", "http://talentforce.ru/")
                .checkWebAddressRequiredField()
                .clickSave();
        page(WidgetEditViewPage.class)
                .checkEditWebPage()
                .clickCancelButton();
        assertThat(Selenide.switchTo().alert().getText()).isEqualTo("Закрыть без сохранения изменений?");
        Selenide.switchTo().alert().accept();
        page(HomePage.class)
                .checkWebPageFrame("Инструкция", "https://talentforce.ru/helptf");
    }
}