package ru.t1.consulting.talentforce.tests.ui.users.userCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.components.regular.RegularModal;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.users.UsersPage;
import ru.t1.consulting.talentforce.pages.users.UsersViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.UserFilter.LOGIN;
import static ru.t1.consulting.talentforce.pages.elements.table.Table.TableAlert.USER_FILTERS;
import static ru.t1.consulting.talentforce.pages.users.UsersPage.UserListButton.USERS_FILTER;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@TmsLinks({@TmsLink("HRCRM-4719"), @TmsLink("HRCRM-13792"), @TmsLink("HRCRM-12811"), @TmsLink("HRCRM-13792")})
@Epic("Пользователи")
@Feature("Карточка пользователя")
@DisplayName("Удаление пользователя")
public class DeleteUserTest extends BaseTest {

    private static VacancyModel vacancy;
    private UserModel admin;
    private UserModel testUser;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        admin = userManager.createAdmin();
        testUser = userManager.createUser(idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(testUser);
        userManager.deleteUser(admin);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("28115")
    @DisplayName("ТК1. Удаление пользователя (пользователь является участником в вакансии)")
    public void deleteUserWithVacancy() {
        step("Подготовка ТД", () -> vacancyManager.setAssignedUser(vacancy.getId(), testUser.getId()));
        openPage(admin, UsersViewPage.class, testUser.getId())
                .checkButtonVisible("Удалить", false);
    }

    @Test
    @AllureId("28116")
    @DisplayName("ТК2. Удаление пользователя")
    public void deleteUser() {
        openPage(admin, UsersViewPage.class, testUser.getId())
                .clickButton("Удалить");
        RegularModal.byTitle("Удалить пользователя")
                .checkText("Вы действительно хотите удалить пользователя?")
                .checkButtonVisible("Ок", true)
                .checkButtonVisible("Отмена", true)
                .clickButton("Отмена");
        page(UsersViewPage.class)
                .checkFIO(testUser)
                .clickButton("Удалить");
        new ModalWindow("Удалить пользователя")
                .clickButton("Ок", UsersPage.class)
                .clickButton(USERS_FILTER, FilterModalWindow.class)
                .setValue(LOGIN, testUser.getUser_name())
                .clickButton("Применить");
        page(UsersPage.class)
                .checkUserCountInfo(0)
                .checkFilterActivityIcon(true)
                .getUserTable()
                .checkTableAlert(USER_FILTERS);
    }
}
