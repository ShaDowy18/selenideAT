package ru.t1.consulting.talentforce.tests.ui.users.userList;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.t1.consulting.talentforce.api.schema.role.request.EditRoleRequestModel;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.users.UsersEditPage;
import ru.t1.consulting.talentforce.pages.users.UsersPage;
import ru.t1.consulting.talentforce.pages.users.UsersViewPage;
import ru.t1.consulting.talentforce.testdata.faker.GeneratorTestData;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.sleep;
import static io.qameta.allure.Allure.parameter;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.ALL;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.CommonRolePermission.INSTALL;
import static ru.t1.consulting.talentforce.api.schema.rolesPermissions.GlobalRolePermissions.AVAILABLE;
import static ru.t1.consulting.talentforce.pages.BasePage.PageItems.USERS;
import static ru.t1.consulting.talentforce.pages.HomePage.BlockNames.SAVED_FILTERS_CANDIDATES;
import static ru.t1.consulting.talentforce.pages.HomePage.BlockNames.SAVED_FILTERS_VACANCY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.nameRoleAutoRecruiter;

@Ui
@TmsLinks({@TmsLink("HRCRM-2972"), @TmsLink("HRCRM-13792"), @TmsLink("HRCRM-12811"), @TmsLink("HRCRM-13792")})
@Epic("Пользователи")
@Feature("Список пользователей")
@DisplayName("Создание пользователя")
public class UserCreationTest extends BaseTest {

    private static final String password = gtd.generateRandomString(7, true, true) + "a!";
    private final String lastName = gtd.getRandomLastNameEu();
    private final String firstName = gtd.getRandomFirstNameEu();
    private UserModel admin;
    private UserModel regularUser;
    private UserModel createdUser;

    @BeforeEach
    public void preparedTD() {
        admin = userManager.createAdmin();
        regularUser = userManager.createUser(idRoleAutoRecruiter);
        new Role(admin).editRole(idRoleAutoRecruiter,
                EditRoleRequestModel.builder()
                        .record(idRoleAutoRecruiter)
                        .returnRecord(idRoleAutoRecruiter)
                        .userGlobalPermission(AVAILABLE.getValue())
                        .userDeletePermission(ALL.getValue())
                        .userCreatePermission(INSTALL.getValue())
                        .userEditPermission(ALL.getValue())
                        .build());
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(admin);
        userManager.deleteUser(regularUser);
        if (createdUser != null)
            userManager.deleteUser(createdUser);
    }

    @Test
    @AllureId("651")
    @Tag("Smoke")
    @DisplayName("ТК1. Создание пользователя")
    public void createUser() {
        String userName = firstName.toLowerCase() + lastName.toLowerCase();
        if (sql.checkPresenceUserLogin(userName))
            userName += gtd.getValue1X();
        openPage(admin, UsersPage.class)
                .clickButton(UsersPage.UserListButton.USER_CREATE, UsersEditPage.GeneralSettings.class)
                .checkHeaderCreatePage()
                .inputText("Фамилия", lastName)
                .inputText("Имя", firstName)
                .inputText("Логин", userName)
                .chooseOption("Статус", "Активен")
                .chooseOption("Тип пользователя", "Обычный пользователь")
                .inputText("Должность", "Autotest")
                .chooseOption("Основная роль пользователя", nameRoleAutoRecruiter)
                .inputText("Новый пароль", password)
                .inputText("Подтвердите пароль", password)
                .inputText("Почта", userName + "@nota.tech")
                .clickButton("Создать", UsersEditPage.class)
                .backToProfile();
        createdUser = sql.getUserByUserName(userName);
        page(UsersViewPage.class)
                .checkFIO(createdUser)
                .checkField("Логин", userName)
                .checkField("Тип пользователя", "Обычный пользователь")
                .checkField("Статус", "Активен")
                .checkField("Основная роль", nameRoleAutoRecruiter)
                .checkField("Почта", userName + "@nota.tech")
                .checkField("Телефон", "");
    }

    @Test
    @AllureId("931")
    @DisplayName("ТК2. Проверка создания шаблонов фильтрации по умолчанию при создании пользователя")
    public void createTemplatesWhenCreatedUser() {
        step("Подготовка ТД", () -> {
            String userName = firstName.toLowerCase() + lastName.toLowerCase();
            if (sql.checkPresenceUserLogin(userName))
                userName = userName + new GeneratorTestData().getValue1X();
            openPage(admin, UsersPage.class)
                    .clickButton(UsersPage.UserListButton.USER_CREATE, UsersEditPage.GeneralSettings.class)
                    .inputText("Фамилия", lastName)
                    .inputText("Имя", firstName)
                    .inputText("Логин", userName)
                    .chooseOption("Статус", "Активен")
                    .chooseOption("Тип пользователя", "Обычный пользователь")
                    .inputText("Должность", "Autotest")
                    .chooseOption("Основная роль пользователя", nameRoleAutoRecruiter)
                    .inputText("Новый пароль", "1")
                    .inputText("Подтвердите пароль", "1")
                    .inputText("Почта", userName + "@nota.tech")
                    .clickButton("Создать", UsersEditPage.class)
                    .backToProfile();
            createdUser = sql.getUserByUserName(userName);
            Selenide.closeWebDriver();
        });
        step("Проверить фильтры в Виджете \"Сохраненные шаблоны фильтров\"", () ->
                openPage(createdUser, HomePage.class)
                        .checkVisibleWidget("Сохраненные шаблоны фильтров")
                        .checkSavedSearchBlocks("Кандидаты", true)
                        .checkSavedSearchBlocks("Вакансии", true)
                        .checkRecordsBlockOnSavedSearchWidget(SAVED_FILTERS_CANDIDATES, "Кадровый резерв")
                        .checkRecordsBlockOnSavedSearchWidget(SAVED_FILTERS_CANDIDATES, "Кандидаты +18, сортировка по опыту работы")
                        .checkRecordsBlockOnSavedSearchWidget(SAVED_FILTERS_CANDIDATES, "Добавленные кандидаты из HH")
                        .checkRecordsBlockOnSavedSearchWidget(SAVED_FILTERS_VACANCY, "Мои открытые вакансии")
                        .checkRecordsBlockOnSavedSearchWidget(SAVED_FILTERS_VACANCY, "Вакансии на паузе")
                        .checkRecordsBlockOnSavedSearchWidget(SAVED_FILTERS_VACANCY, "Открытые вакансии в прошлом месяце"));

    }

    @ParameterizedTest
    @AllureId("28264")
    @ValueSource(strings = {"1", "AT", "AT1", "AT@notatech", "АТ", "AT@nota.", "AT@.tech", "@nota.tech"})
    @DisplayName("Проверка валидации почты при создании пользователя")
    public void checkEmailValidation(String format) {
        parameter("Некорректный формат email", format);
        String userName = firstName.toLowerCase() + lastName.toLowerCase();
        openPage(regularUser, UsersPage.class)
                .clickButton(UsersPage.UserListButton.USER_CREATE, UsersEditPage.GeneralSettings.class)
                .inputText("Фамилия", lastName)
                .inputText("Имя", firstName)
                .inputText("Логин", userName)
                .inputText("Должность", "Autotest")
                .chooseOption("Основная роль пользователя", nameRoleAutoRecruiter)
                .inputText("Новый пароль", password)
                .inputText("Подтвердите пароль", password)
                .clickButton("Создать", UsersEditPage.GeneralSettings.class)
                .checkErrorField("Почта", "Необходимо заполнить поле")
                .inputText("Почта", format)
                .checkErrorField("Почта", "Введенный email указан некорректно")
                .inputText("Почта", userName + "@nota.tech")
                .clickButton("Создать", UsersEditPage.class);
        sleep(5000);
        createdUser = sql.getUserByUserName(userName);
        page(UsersEditPage.class)
                .checkBreadCrumbs(USERS, "Пользователи",
                        createdUser.getLast_name() + " " + createdUser.getFirst_name(), "Редактирование");
    }
}
