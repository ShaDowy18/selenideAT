package ru.t1.consulting.talentforce.tests.ui.catalogs.vacancyNames;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.VacancyNamesPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages.RoleDetailViewPage.CustomSettingsActions.EDIT;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9379")
@Priority(PriorityLevel.MEDIUM)
@Epic("Справочники")
@Feature("Наименование вакансий")
@DisplayName("Создание наименования вакансий")
public class CreatingVacancyNameTest extends BaseTest {

    private static String roleId;
    private UserModel admin;
    private UserModel user;
    private String vacancyName = "Хороший тестировщик";

    @AfterAll
    public static void deleteRole() {
        userManager.deleteRoleByName("Check access to create job title");
    }

    @BeforeEach
    public void createTD() {
        admin = userManager.createAdmin();
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        sql.getSQLVacancies().deleteVacancyName(vacancyName);
    }

    @Test
    @AllureId("956")
    @DisplayName("ТК1. Создание наименования вакансий из формы редактирования")
    public void creatingVacancyNameFromEditForm() {
        openPage(user, VacancyEditPage.class)
                .inputNewVacancyName(vacancyName)
                .checkVisibilityOfVacancyName(vacancyName, false)
                .checkAddAction(true)
                .clickAddAction()
                .checkVisibilityOfVacancyName(vacancyName, true)
                .checkAddAction(false);
        String vacancyNameId = sql.getSQLVacancies().getVacancyNameId(vacancyName);
        assertThat(vacancyNameId).isNotEmpty();
        openPage(VacancyEditPage.class)
                .inputNewVacancyName(vacancyName)
                .checkVisibilityOfVacancyName(vacancyName, true)
                .checkAddAction(false);
    }

    @Test
    @AllureId("957")
    @DisplayName("ТК2. Проверка недоступности добавления наименования вакансии отличающейся только регистром")
    public void checkCreationOfCaseInsensitiveVacancyName() {
        step("Подготовка ТД", () -> {
            vacancyName = sql.getSQLVacancies().getRandomTitleVacancy().getName();
        });
        openPage(user, VacancyEditPage.class)
                .inputNewVacancyName(vacancyName.toUpperCase())
                .checkVisibilityOfVacancyName(vacancyName, true)
                .checkAddAction(false);
    }

    @Test
    @AllureId("958")
    @DisplayName("ТК3. Проверка отсутствия доступа к созданию нового наименования вакансии")
    public void absenceOfAccessForCreatingVacancyName() {
        step("Подготовка ТД", () -> {
            roleId = userManager.createRole("Check access to create job title");
            new Role(admin).editRole(roleId);
            userManager.setRole(user, roleId);
            openPage(admin, HomePage.class);
            openPage(RoleDetailViewPage.class, roleId)
                    .selectValue("Наименования вакансий", EDIT, "Нет")
                    .save();
            Selenide.closeWindow();
        });
        openPage(user, VacancyEditPage.class)
                .inputNewVacancyName(vacancyName)
                .checkVisibilityOfVacancyName(vacancyName, false)
                .checkAddAction(false);
    }

    @Test
    @AllureId("959")
    @DisplayName("ТК4. Создание наименования вакансий в справочнике")
    public void creatingVacancyNameInCatalog() {
        openPage(user, VacancyNamesPage.class)
                .createVacancyName(vacancyName);
        openPage(VacancyNamesPage.class)
                .checkVacancyName(vacancyName);
        openPage(VacancyEditPage.class)
                .inputNewVacancyName(vacancyName)
                .checkVisibilityOfVacancyName(vacancyName, true)
                .checkAddAction(false);
    }
}
