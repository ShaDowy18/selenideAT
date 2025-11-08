package ru.t1.consulting.talentforce.tests.ui.users.userCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.users.PasswordModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.users.RoleModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.users.StatusModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.users.UsersEditPage;
import ru.t1.consulting.talentforce.pages.users.UsersViewPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.faker.Fio;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.LINE_MANAGER;
import static ru.t1.consulting.talentforce.pages.users.UsersEditPage.Mail.EmailCheckbox;
import static ru.t1.consulting.talentforce.pages.users.UsersEditPage.Sections.*;
import static ru.t1.consulting.talentforce.pages.users.UsersViewPage.Tabs.HISTORY;
import static ru.t1.consulting.talentforce.pages.users.UsersViewPage.Tabs.ROLES;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.nameRoleAutoRecruiter;

@Ui
@TmsLinks({@TmsLink("HRCRM-4718"), @TmsLink("HRCRM-13792"), @TmsLink("HRCRM-12811"), @TmsLink("HRCRM-13792")})
@Epic("Пользователи")
@Feature("Карточка пользователя")
@DisplayName("Редактирование пользователя")
public class EditUserTest extends BaseTest {

    private static VacancyModel vacancy;
    private UserModel admin;
    private UserModel testUser;
    private UsersViewPage usersViewPage;

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        testUser = userManager.createUser();
        usersViewPage = openPage(admin, UsersViewPage.class, testUser.getId());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(testUser);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("28244")
    @Story("Автоответы для HH.ru")
    @DisplayName("Заполнение раздела Автоответы")
    public void fillingAutoResponsesSection() {
        usersViewPage.clickButton("Редактировать", UsersEditPage.class)
                .goToSection(AUTO_RESPONSES, UsersEditPage.AutoResponses.class)
                .inputText("Приглашение кандидата", "Приглашаю")
                .inputText("Отказ кандидату", "Отказываю")
                .clickSave();
    }

    @Test
    @AllureId("28253")
    @Story("Вкладка История")
    @DisplayName("Запись изменений во вкладку История")
    public void checkHistoryTab() {
        String password = gtd.generateRandomString(7, true, true) + "!";
        Fio randomFIO = gtd.getRandomFIO();
        String randomPhone = gtd.getPhoneTenNumber();
        usersViewPage
                .clickButton("Изменить пароль", PasswordModalWindow.class)
                .inputText("Новый пароль", password)
                .inputText("Подтвердите пароль", password)
                .clickButton("Изменить", UsersViewPage.class)
                .goToTab(HISTORY)
                .getHistoryTab()
                .checkUserHistoryRecord(admin, "пароль");
        usersViewPage.clickButton("Редактировать", UsersEditPage.class)
                .goToSection(GENERAL, UsersEditPage.GeneralSettings.class)
                .chooseOption("Тип пользователя", "Администратор")
                .clickSave()
                .backToProfile()
                .goToTab(HISTORY)
                .getHistoryTab()
                .checkUserHistoryRecord(admin, "Тип пользователя", "Обычный пользователь", "Администратор");
        usersViewPage.clickButton("Редактировать", UsersEditPage.class)
                .goToSection(GENERAL, UsersEditPage.GeneralSettings.class)
                .inputText("Фамилия", randomFIO.lastName())
                .clickSave()
                .backToProfile()
                .goToTab(HISTORY)
                .getHistoryTab()
                .checkUserHistoryRecord(admin, "Фамилия", testUser.getLast_name(), randomFIO.lastName());
        usersViewPage.clickButton("Редактировать", UsersEditPage.class)
                .goToSection(GENERAL, UsersEditPage.GeneralSettings.class)
                .inputText("Имя", randomFIO.firstName())
                .clickSave()
                .backToProfile()
                .goToTab(HISTORY)
                .getHistoryTab()
                .checkUserHistoryRecord(admin, "Имя", testUser.getFirst_name(), randomFIO.firstName());
        usersViewPage.clickButton("Редактировать", UsersEditPage.class)
                .goToSection(GENERAL, UsersEditPage.GeneralSettings.class)
                .inputText("Отчество", randomFIO.middleName())
                .clickSave()
                .backToProfile()
                .goToTab(HISTORY)
                .getHistoryTab()
                .checkUserHistoryRecord(admin, "Отчество", testUser.getMiddle_name(), randomFIO.middleName());
        usersViewPage.clickButton("Редактировать", UsersEditPage.class)
                .goToSection(GENERAL, UsersEditPage.GeneralSettings.class)
                .inputText("Телефон", randomPhone)
                .clickSave()
                .backToProfile()
                .goToTab(HISTORY)
                .getHistoryTab()
                .checkUserHistoryRecord(admin, "Телефон", testUser.getPhone(), randomPhone);
        usersViewPage.clickButton("Изменить статус", StatusModalWindow.class)
                .setStatus("Неактивен")
                .clickButton("Изменить", UsersViewPage.class);
        refresh();
        usersViewPage.goToTab(HISTORY)
                .getHistoryTab()
                .checkUserHistoryRecord(admin, "Статус", "Активен", "Неактивен");
        usersViewPage.clickButton("Редактировать", UsersEditPage.class)
                .goToSection(GENERAL, UsersEditPage.GeneralSettings.class)
                .chooseOption("Основная роль пользователя", nameRoleAutoRecruiter)
                .clickSave()
                .backToProfile()
                .goToTab(HISTORY)
                .getHistoryTab()
                .checkUserHistoryRecord(admin, "Основная роль", "", nameRoleAutoRecruiter);
        usersViewPage.goToTab(ROLES)
                .clickButton("Добавить роль", RoleModalWindow.class)
                .chooseOption("Заказчик")
                .clickButton("Изменить", UsersViewPage.class)
                .checkAlert("Роли успешно изменены")
                .goToTab(HISTORY)
                .getHistoryTab()
                .checkUserHistoryRecord(admin, "Дополнительная роль пользователя", "", nameRoleAutoRecruiter + ", Заказчик");
    }

    @Test
    @AllureId("28245")
    @Story("Календари")
    @DisplayName("Использовать текущие настройки почты, если почта не заполнена")
    public void checkEmptyMail() {
        usersViewPage.clickButton("Редактировать", UsersEditPage.class)
                .goToSection(CALENDARS, UsersEditPage.Calendars.class)
                .clickButton("Использовать текущие настройки почты", UsersEditPage.Calendars.class)
                .checkErrorAlert("Почта не заполнена");
    }

    @Test
    @AllureId("28252")
    @Story("Дополнительно")
    @DisplayName("Заполнение раздела Дополнительно")
    public void checkAdditionalSection() {
        usersViewPage.clickButton("Редактировать", UsersEditPage.class)
                .goToSection(ADDITIONAL, UsersEditPage.Additional.class)
                .checkPrefillingField()
                .inputText("Символ разделителя при экспорте данных", ";", UsersEditPage.Additional.class)
                .clickSave()
                .goToSection(ADDITIONAL, UsersEditPage.Additional.class)
                .checkField("Символ разделителя при экспорте данных", ";");
    }

    @Test
    @AllureId("28285")
    @Story("Дополнительно")
    @DisplayName("Чек-бокс Отображать полные имена пользователей")
    public void checkFullNameCheckbox() {
        step("Подготовка ТД", () -> {
            userManager.setRole(testUser, idRoleAutoRecruiter);
            vacancy = vacancyManager.createVacancy();
            vacancyManager.setAssignedUser(vacancy.getId(), testUser.getId());
        });
        usersViewPage.clickButton("Редактировать", UsersEditPage.class)
                .goToSection(ADDITIONAL, UsersEditPage.Additional.class)
                .checkPrefillingField()
                .clickSave()
                .backToProfile()
                .clickButton("Войти как " + testUser.getLast_name() + " " + testUser.getFirst_name());
        sleep(500);
        openPage(VacancyViewPage.class, vacancy.getId())
                .goToTab(DescriptionTab.class)
                .checkValue(LINE_MANAGER, "Administrator Admin");

    }

    @Test
    @AllureId("28285")
    @Story("Дополнительные роли")
    @DisplayName("Изменение дополнительной роли")
    public void editAdditionalRole() {
        step("Подготовка ТД", () -> {
            usersViewPage.clickButton("Добавить роль", RoleModalWindow.class)
                    .checkModalWindow()
                    .checkVisibilityDropDown()
                    .chooseOption("Рекрутер")
                    .clickButton("Изменить", UsersViewPage.class);
        });
        usersViewPage.clickButton("Добавить роль", RoleModalWindow.class)
                .chooseOption("Рекрутер")
                .chooseOption("Заказчик")
                .clickButton("Изменить", UsersViewPage.class)
                .checkAlert("Роли успешно изменены")
                .goToTab(HISTORY)
                .getHistoryTab()
                .checkUserHistoryRecord(admin, "Дополнительная роль пользователя", "Рекрутер", "Заказчик");
    }

    @Test
    @AllureId("28290")
    @Story("Дополнительные роли")
    @DisplayName("Удаление дополнительной роли")
    public void deleteAdditionalRole() {
        step("Подготовка ТД", () -> {
            usersViewPage.clickButton("Добавить роль", RoleModalWindow.class)
                    .checkModalWindow()
                    .checkVisibilityDropDown()
                    .chooseOption("Рекрутер")
                    .clickButton("Изменить", UsersViewPage.class);
        });
        usersViewPage
                .getRoleTable()
                .deleteRole("Рекрутер");
        usersViewPage.goToTab(HISTORY)
                .getHistoryTab()
                .checkUserHistoryRecord(admin, "Дополнительная роль пользователя", "Рекрутер", true);
    }

    @Test
    @AllureId("349")
    @Story("Настройка почты")
    @DisplayName("ТК1. Настройка входящей почты")
    public void inboundMailSettings() {
        openPage(UsersViewPage.class, admin.getId())
                .clickButton("Редактировать", UsersEditPage.class)
                .goToSection(EMAIL, UsersEditPage.Mail.class)
                .selectValue("Протокол", "SMTP/IMAP")
                .selectValue("Почтовая служба", "Yandex")
                .inputText("Порт исходящей почты", "993")
                .selectValue("Включить SSL/TLS для исходящей почты", "SSL")
                .inputText("Имя пользователя", TestConfig.config.mailLogin())
                .inputText("Почта", TestConfig.config.mailLogin())
                .inputText("Пароль для приложений", TestConfig.config.mailPassword())
                .inputText("Сервер входящей почты", "imap.yandex.ru")
                .setCheckbox(EmailCheckbox.USE_SMTP)
                .setCheckbox(EmailCheckbox.SAVE_SENT)
                .clickTestSettings(true);
    }

    @Test
    @AllureId("977")
    @Story("Настройка почты")
    @DisplayName("ТК2. Настройка исходящей почты")
    public void outboundMailSettings() {
        openPage(UsersViewPage.class, admin.getId())
                .clickButton("Редактировать", UsersEditPage.class)
                .goToSection(EMAIL, UsersEditPage.Mail.class)
                .selectValue("Протокол", "SMTP/IMAP")
                .selectValue("Почтовая служба", "Yandex")
                .inputText("Почта", admin.getUser_name() + "@nota.tech")
                .inputText("Имя пользователя", admin.getUser_name())
                .inputText("Сервер исходящей почты", TestConfig.config.mailSmtpServer())
                .inputText("Порт исходящей почты", TestConfig.config.mailSmtpPort())
                .selectValue("Включить SSL/TLS для исходящей почты", "Нет данных")
                .clickSendingTestEmail(true);
        getMailHogHelper().openMessage("SuiteCRM - тест настроек электронной почты")
                .containsText("Это сообщение было отправлено с целью проверки настроек сервера исходящей почты SuiteCRM. " +
                        "Получение этого письма свидетельствует о корректных настройках сервера исходящей почты.");
    }

    @Test
    @AllureId("284")
    @Story("Настройка почты")
    @DisplayName("ТК3. Негативные проверки настройки почты пользователя")
    public void negativeChecksMailSettings() {
        openPage(UsersViewPage.class, admin.getId())
                .clickButton("Редактировать", UsersEditPage.class)
                .goToSection(EMAIL, UsersEditPage.Mail.class)
                .selectValue("Протокол", "SMTP/IMAP")
                .selectValue("Почтовая служба", "Yandex");
        step("Ввести некорректные данные в поля Исходящие E-mail", () ->
                page(UsersEditPage.Mail.class)
                        .inputText("Сервер исходящей почты", "smtp.yandex.ru")
                        .setCheckbox(EmailCheckbox.USE_SMTP)
                        .inputText("Имя пользователя", "talent.force@yandex.ru")
                        .inputText("Пароль для приложений", "negative_test")
                        .inputText("Почта", "talent.force@yandex.ru")
                        .inputText("Порт исходящей почты", "465")
                        .selectValue("Включить SSL/TLS для исходящей почты", "SSL"))
                .clickSendingTestEmail(false);
        step("Ввести некорректные данные в поля Входящие E-mail", () ->
                page(UsersEditPage.Mail.class)
                        .inputText("Порт входящей почты", "993")
                        .selectValue("Включить SSL для входящей почты", "Да")
                        .inputText("Имя пользователя", "talent.force@yandex.ru")
                        .inputText("Пароль для приложений", "negative_test")
                        .inputText("Сервер входящей почты", "imap.yandex.ru")
                        .setCheckbox(EmailCheckbox.SAVE_SENT))
                .clickTestSettings(false);
    }

    @Test
    @AllureId("28265")
    @Story("Основные настройки")
    @DisplayName("Редактирование профиля пользователя. Раздел «Основные настройки»")
    public void editUser() {
        usersViewPage.clickButton("Редактировать", UsersEditPage.class)
                .checkBreadCrumbs(UsersEditPage.class,
                        "Пользователи", testUser.getLast_name() + " " + testUser.getFirst_name(), "Редактирование")
                .goToSection(GENERAL, UsersEditPage.GeneralSettings.class)
                .checkFieldsDisplaying()
                .inputText("Почта", "")
                .checkErrorField("Почта", "Необходимо заполнить поле")
                .clickSave();
        page(UsersEditPage.GeneralSettings.class)
                .inputText("Почта", "AT@nota.tech")
                .clickSave()
                .backToProfile()
                .checkField("Почта", "AT@nota.tech");
    }

    @Test
    @AllureId("28113")
    @DisplayName("Переход в режим редактирования")
    public void editMode() {
        usersViewPage.clickButton("Редактировать", UsersEditPage.class)
                .checkBreadCrumbs(UsersEditPage.class,
                        "Пользователи", testUser.getLast_name() + " " + testUser.getFirst_name(), "Редактирование")
                .checkSections()
                .goToSection(GENERAL, UsersEditPage.GeneralSettings.class)
                .checkURL(testUser)
                .checkBreadCrumbs(UsersEditPage.GeneralSettings.class,
                        "Пользователи", testUser.getLast_name() + " " + testUser.getFirst_name(), "Редактирование", "Основные настройки")
                .inputText("Почта", testUser.getUser_name() + "@nota.tech")
                .clickSave()
                .goToSection(AUTO_RESPONSES, UsersEditPage.AutoResponses.class)
                .inputText("Приглашение кандидата", "Приглашаю")
                .inputText("Отказ кандидату", "Отказываю")
                .clickSave()
                .checkBreadCrumbs(UsersEditPage.class,
                        "Пользователи", testUser.getLast_name() + " " + testUser.getFirst_name(), "Редактирование");
    }
}
