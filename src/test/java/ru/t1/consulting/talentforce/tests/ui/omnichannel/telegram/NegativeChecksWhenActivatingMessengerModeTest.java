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
import ru.t1.consulting.talentforce.pages.ActionConfirmPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.Tabs;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@TmsLink("HRCRM-2522")
@Priority(PriorityLevel.MEDIUM)
@Epic("Омниканальность")
@Feature("Telegram")
@DisplayName("Негативные проверки при активации режима мессенджера")
public class NegativeChecksWhenActivatingMessengerModeTest extends BaseTest {

    //todo убрать хардкод
    private final String textPopup2 = "Кандидат еще не зарегистрирован в Telegram. Попробуйте другой канал связи.";
    private UserModel user;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("649")
    @DisplayName("ТК1. Отсутствие связи с Telegram в профиле пользователя")
    public void withoutTelegramSession() {
        openPage(user, CandidateViewPage.class, candidateManager.createCandidate().getId())
                .goToTab(Tabs.COMMUNICATIONS)
                .getCommunicationsTab()
                .checkVisibleColorStartDialog()
                .clickStartDialog();
        String textPopup1 = "Отсутствует настройка связи с Telegram. Создайте сессию в настройках профиля";
        page(ActionConfirmPage.class).checkPopUpText(textPopup1);
    }

    @Test
    @AllureId("520")
    @DisplayName("ТК2. Отсутствие профиля Telegram у кандидата")
    public void withoutTelegram() {
//        String candidate2 = "a0d7e823-7010-4ffa-adc2-c10a770c04c4";
        openPage(user, CandidateViewPage.class, candidateManager.createCandidateWithRequiredFields(user).getId())
                .goToTab(Tabs.COMMUNICATIONS)
                .getCommunicationsTab()
                .checkVisibleColorCheckDialog()
                .clickCheckDialog();
        page(ActionConfirmPage.class)
                .checkPopUpText(textPopup2);

    }

    @Test
    @AllureId("523")
    //@Disabled
    @DisplayName("ТК3. Некорректный профиль Telegram у кандидата")
    public void incorrectTelegramProfile() {
        String candidate3 = "7e8b71c6-30bc-cf65-d64e-60d32d872698";
        openPage(user, CandidateViewPage.class, candidate3)
                .goToTab(Tabs.COMMUNICATIONS)
                .getCommunicationsTab()
                .checkVisibleColorStartDialog()
                .clickStartDialog();
        page(ActionConfirmPage.class)
                .checkPopUpText(textPopup2);

    }

    @Test
    @AllureId("519")
    //@Disabled
    @DisplayName("ТК4. Некорректное значения профиля Telegram у кандидата")
    public void incorrectTelegramProfileValue() {
        String candidate4 = "7a5c226d-37b2-23b2-f8d3-60d2fc93361c";
        openPage(user, CandidateViewPage.class, candidate4)
                .goToTab(Tabs.COMMUNICATIONS)
                .getCommunicationsTab()
                .checkVisibleColorStartDialog()
                .clickStartDialog();
        String textPopup3 = "Указан неверный логин Telegram. Попробуйте другой канал связи.";
        page(ActionConfirmPage.class).checkPopUpText(textPopup3);

    }

}
