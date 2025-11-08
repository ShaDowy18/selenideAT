package ru.t1.consulting.talentforce.tests.ui.administration.systemMail;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.AdministrationPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.SettingUpEmailPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.SettingUpEmailPage.EmailCheckbox;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.SettingUpEmailPage.EmailField;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-5166")
@Priority(PriorityLevel.MEDIUM)
@Epic("Администрирование")
@Feature("Системная почта")
@DisplayName("Настройка системной почты. Отправка тестового письма.")
public class SettingUpSystemMailTest extends BaseTest {

    private UserModel admin;

    @BeforeEach
    public void preparedTD() {
        admin = userManager.createAdmin();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("277")
    @Tag("Smoke")
    @DisplayName("Настройка системной почты. Отправка тестового письма.")
    public void settingUpSystemMail() {
        openPage(admin, SettingUpEmailPage.class)
                .fillField(EmailField.FROM_NAME, TestConfig.config.mailStandName())
                .fillField(EmailField.FROM_ADDRESS, TestConfig.config.mailStandAddress())
                .fillField(EmailField.SMTP_SERVER, TestConfig.config.mailSmtpServer())
                .fillField(EmailField.SMTP_PORT, "1025")
                .setCheckbox(EmailCheckbox.USE_SMTP, false)
                .setCheckbox(EmailCheckbox.SEND_AS_THEMSELVES, false)
                .selectProtocol("Нет данных")
                .clickSave();
        page(AdministrationPage.class)
                .checkAdministrationPageIsOpen();

        openPage(SettingUpEmailPage.class)
                .checkField(EmailField.FROM_NAME, TestConfig.config.mailStandName())
                .checkField(EmailField.FROM_ADDRESS, TestConfig.config.mailStandAddress())
                .checkField(EmailField.SMTP_SERVER, TestConfig.config.mailSmtpServer())
                .checkCheckbox(EmailCheckbox.USE_SMTP, false)
                .checkCheckbox(EmailCheckbox.SEND_AS_THEMSELVES, false)
                .checkField(EmailField.SMTP_PORT, TestConfig.config.mailSmtpPort())
                .checkSelectProtocol("Нет данных")
                .clickSendingTestEmail();
        getMailHogHelper().openMessage("SuiteCRM - тест настроек электронной почты")
                .containsText("Это сообщение было отправлено с целью проверки настроек сервера исходящей почты SuiteCRM. " +
                        "Получение этого письма свидетельствует о корректных настройках сервера исходящей почты.");
    }
}
