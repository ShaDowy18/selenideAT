package ru.t1.consulting.talentforce.tests.ui.omnichannel.telegram;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.Tabs;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-2520")
@Priority(PriorityLevel.MEDIUM)
@Epic("Омниканальность")
@Feature("Telegram")
@DisplayName("Поиск профиля Telegram по номеру телефона")
public class SearchTelegramProfileTest extends BaseTest {

    private String candidate;
    private UserModel admin;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("648")
    @DisplayName("ТК. Поиск профиля Telegram по номеру телефона")
    public void searchTelegramProfile() {
        List<String> listType = sql.getSQLCandidates().getValueTypeCommunication(candidate);
        assertThat(listType).as("Проверка отсутствия у кандидата средства связи Telegram").doesNotContain("telegram");
//        asserts.isTrue(checkTelegramSession("tfsts"),"Проверка активности сессии");
        openPage(admin, CandidateViewPage.class, candidate)
                .goToTab(Tabs.COMMUNICATIONS)
                .getCommunicationsTab()
                .clickStartDialog();
        refreshPage();
        page(CandidateViewPage.class)
                .checkContact(CandidateManager.MeansOfCommunication.TELEGRAM, "tfsts");
    }
}
