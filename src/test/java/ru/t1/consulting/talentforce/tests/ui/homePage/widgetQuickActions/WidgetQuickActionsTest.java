package ru.t1.consulting.talentforce.tests.ui.homePage.widgetQuickActions;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateEditPage;
import ru.t1.consulting.talentforce.pages.coordinations.RequestEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.switchTo;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("apavlovichev")
@TmsLink("HRCRM-9020")
@Priority(PriorityLevel.HIGH)
@Epic("Главная страница")
@Feature("Виджет \"Быстрые действия\"")
@DisplayName("Проверка виджета \"Быстрые действия\"")
public class WidgetQuickActionsTest extends BaseTest {
    private UserModel user;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void afterEach() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("925")
    @DisplayName("ТК1. Проверка виджета \"Быстрые действия\"")
    public void checkWidgetQuickActions() {
        openPage(user, HomePage.class)
                .checkVisibleWidget("Быстрые действия")
                .checkNewActionsBlocks("Новая заявка", true)
                .checkNewActionsBlocks("Новая вакансия", true)
                .checkNewActionsBlocks("Новый кандидат", true)
                .goToCreate("Новая заявка");
        switchTo().window(1);
        page(RequestEditPage.class)
                .checkBreadCrumbs("Создание");
        Selenide.closeWindow();
        switchTo().window(0);

        page(HomePage.class)
                .goToCreate("Новая вакансия");
        switchTo().window(1);
        page(VacancyEditPage.class)
                .checkBreadCrumbs("Вакансии", "Создание");
        Selenide.closeWindow();
        switchTo().window(0);

        page(HomePage.class)
                .goToCreate("Новый кандидат");
        switchTo().window(1);
        page(CandidateEditPage.class)
                .checkBreadCrumbs("Кандидаты", "Создание");
    }
}
