package ru.t1.consulting.talentforce.tests.ui.omnichannel.telegram;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.Tabs;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-2406")
@Priority(PriorityLevel.MEDIUM)
@Epic("Омниканальность")
@Feature("Telegram")
@DisplayName("Работа с Telegram в режиме мессенджера")
public class WorkWithTelegramMessengerModeTest extends BaseTest {

    //private final String idValueTypeCommunication = "c13f03c6-c445-48f4-976d-87df6fc0c48a";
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
    @AllureId("644")
    @Disabled
    @DisplayName("ТК. Проверка работы телеграмм")
    public void workWithTelegram() {
        String candidate = "e3ed9cd4-c5fb-6d37-a9db-60c87e243604";
        List<String> listType = sql.getSQLCandidates().getValueTypeCommunication(candidate);
        assertThat(listType).as("Проверка присутствия у кандидата средства связи Telegram").contains("telegram");
//        slavrentev
        CandidateViewPage cdvp = openPage(admin, CandidateViewPage.class, candidate);
        assertThat(checkTelegramSession()).as("Проверка активности сессии").isTrue();  // todo этот шаг через rest-assured

        cdvp.goToTab(Tabs.COMMUNICATIONS)
                .getCommunicationsTab()
                .clickStartDialog()
                //todo добавить проверки
//Нажать на кнопку "Нажмите, чтобы начать диалог"
//Отображается:
//- кнопка "Шаблон вложения" //todo нереализованный функционал
//- кнопка "добавить вложение"
//- окно ввода и отправки сообщений (разблокирован режим мессенджера)
                .inputNewMessage("Новое сообщение")
                .sendMessage();
    }
}
