package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.tabs.CommentTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.UserManager;
import ru.t1.consulting.talentforce.testdata.faker.GeneratorTestData;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-2498")
@Priority(PriorityLevel.MEDIUM)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Вкладки")
@Story("Вкладка \"Комментарии\"")
public class CommentTabCheckVisibleTest extends BaseTest {

    private final String commentRecruiter = "Тестовый комментарий " + new GeneratorTestData().getValue1X() + ". Проставлен чек-бокс: Виден только рекрутерам.";
    private final String commentManager = "Тестовый комментарий " + new GeneratorTestData().getValue1X() + ". Чек-бокс не проставлен";
    private VacancyModel vacancy;
    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UserManager.Roles.HIRING_MANAGER);
        vacancy = vacancyManager.createVacancy(user);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("545")
    @DisplayName("ТК1. Проверка видимости комментария. Роль \"Нанимающий менеджер\"")
    public void userRoleHiringManager() {
        openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(CommentTab.class)
                .checkExistComments(false)
                .inputComment(commentManager)
                .sendComment()
                .checkExistComments(true)
                .checkCommentVisible(commentManager, true);
    }
}