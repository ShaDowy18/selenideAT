package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.tabs.CommentTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Priority(PriorityLevel.MEDIUM)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Вкладки")
@Story("Вкладка \"Комментарии\"")
public class CommentTabWorkTest extends BaseTest {

    private UserModel user;
    private VacancyModel vacancy;
    private CommentTab commentTab;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy(user);
        String textComment = "Первый комментарий";
        commentTab = openPage(user, VacancyViewPage.class, vacancy.getId())
                .goToTab(CommentTab.class)
                .addComment(textComment, true)
                .checkLastComment(user, true, textComment,
                        MoscowDateAndTimeConverter.formatDDMMYYYY_HH());
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
    }

    @Test
    @AllureId("647")
    @Tag("Smoke")
    @DisplayName("ТК2. Проверка создания комментария")
    public void checkCreateComment() {
        commentTab
                .sendComment()
                .checkValidationCommentField()
                .addComment("Новый комментарий", true)
                .checkLastComment(user, true, "Новый комментарий",
                        MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM());
    }

    @Test
    @AllureId("1390")
    @DisplayName("ТК3. Проверка редактирования комментария")
    public void checkEditComment() {
        commentTab.editLastComment("Комментарий изменен", false)
                .checkLastComment(user, false, "Комментарий изменен",
                        MoscowDateAndTimeConverter.formatDDMMYYYY_HH());
    }

    @Test
    @AllureId("1391")
    @DisplayName("ТК4. Проверка сортировки комментариев")
    public void checkSortComment() {
        commentTab.addComment("Новый комментарий", false)
                .checkLastComment(user, false, "Новый комментарий",
                        MoscowDateAndTimeConverter.formatDDMMYYYY_HH())
                .checkCommentCount(2);
    }

    @Test
    @AllureId("1392")
    @DisplayName("ТК5. Проверка удаления комментария")
    public void checkDeleteComment() {
        commentTab.deleteLastComment()
                .checkExistComments(false);
    }
}
