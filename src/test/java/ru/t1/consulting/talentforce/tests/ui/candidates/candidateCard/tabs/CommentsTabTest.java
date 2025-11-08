package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.Tabs;
import ru.t1.consulting.talentforce.pages.elements.tabs.CommentTab;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;
import ru.t1.consulting.talentforce.testdata.entitiesManager.UserManager;
import ru.t1.consulting.talentforce.testdata.faker.GeneratorTestData;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;


import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.PHONE_INTERVIEW;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1541")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Вкладки")
@Story("Вкладка \"Комментарии\"")
public class CommentsTabTest extends BaseTest {

    private CandidateModel candidate;
    private VacancyModel vacancy;
    private UserModel user;
    private UserModel mentionedUser;
    private String commentOnlyForRec;
    private String comment;
    private String commentWithUserMention;
    private String commentSecond;
    private String date;
    private List<String> listOfCommentFromDB;
    private String processId;
    private String actionSelectionStage;
    private String workflowName;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        mentionedUser = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate(user);
        commentOnlyForRec = "Тестовый комментарий " + new GeneratorTestData().getValue1X() + ". Проставлен чек-бокс: Виден только рекрутерам.";
        comment = "Тестовый комментарий " + new GeneratorTestData().getValueX();
        commentSecond = "Тестовый комментарий второй" + new GeneratorTestData().getValueX();
        workflowName = "Создание комментария в кандидате (ID кандидата " + candidate.getId() + ")";
    }

    @AfterEach
    public void clearTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        if (vacancy != null) {
            vacancyManager.deleteVacancy(vacancy);
        }
//                sql.getSQLComments().deleteComment(candidate.getId());
        workflowManager.deleteWorkFlow(workflowName);
        if (actionSelectionStage != null && !actionSelectionStage.isEmpty()) {
            sql.setActionsSelectionStage(PHONE_INTERVIEW.getName(),actionSelectionStage);
        }
    }

    @Test
    @AllureId("2422")
    @Tag("Smoke")
    @DisplayName("ТК1. Отображение элементов вкладки \"Комментарии\"")
    public void commentsTab() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(Tabs.COMMENTS)
                .getCommentTab()
                .checkCommentTab()
                .checkExistComments(false)
                .checkCommentField()
                .checkSendButton()
                .checkVisibleSwitcherToRecruiter();
    }

    @Test
    @AllureId("2423")
    @DisplayName("ТК2. Негативные проверки. Отправка пустого сообщения")
    public void emptyMessage() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(Tabs.COMMENTS)
                .getCommentTab()
                .inputComment("")
                .sendComment()
                .checkValidationCommentField();
    }

    @Test
    @AllureId("604")
    @Tag("Smoke")
    @DisplayName("ТК3. Роль пользователя \"Рекрутер\"")
    public void workingWithCommentsByRecruiter() {
        CommentTab tab = openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(Tabs.COMMENTS)
                .getCommentTab();
        date = MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM();
        tab.addComment(commentOnlyForRec, true)
                .checkLastComment(user, true, commentOnlyForRec, date);
        date = MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM();
        tab.addComment(comment, false)
                .checkLastComment(user, false, comment, date);
    }

    @Test
    @AllureId("539")
    @Disabled
    @DisplayName("ТК4. Роль пользователя \"Нанимающий менеджер\"")
    public void workingWithCommentsByNonRecruiter() {
        userManager.setRole(user, UserManager.Roles.HIRING_MANAGER);
        CommentTab tab = openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(Tabs.COMMENTS)
                .getCommentTab();
        date = MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM();
        tab.addComment(commentOnlyForRec, true)
                .checkExistComments(false)
                .addComment(comment, false);
        date = MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM();
        tab.checkLastComment(user, false, comment, date)
                .checkCommentCount(1);
    }

    @Test
    @AllureId("1382")
    @DisplayName("ТК5. Редактирование комментария")
    public void editComment() {
        CommentTab tab = openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(Tabs.COMMENTS)
                .getCommentTab();
        date = MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM();
        tab.addComment(commentOnlyForRec, true)
                .checkLastComment(user, true, commentOnlyForRec, date)
                .editLastComment(comment, false)
                .checkLastComment(user, false, comment, date);
    }

    @Test
    @AllureId("1384")
    @DisplayName("ТК6. Роль пользователя Рекрутер, удаление комментария")
    public void deleteComment() {
        CommentTab tab = openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(Tabs.COMMENTS)
                .getCommentTab();
        date = MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM();
        tab.addComment(commentOnlyForRec, true)
                .checkLastComment(user, true, commentOnlyForRec, date)
                .deleteLastComment()
                .checkExistComments(false);
    }

    // Тест будет проходить только из Jenkins, т.к. там есть доступ к БД Комментариев
    @Test
    @AllureId("40594")
    @DisplayName("ТК7. Отображение элементов вкладки \"Комментарии\". Комментарии есть")
    public void checkElementsCommentTab() {
        CommentTab tab = openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(Tabs.COMMENTS)
                .getCommentTab();
        step("Подготовка ТД", () -> {
            tab.addComment(comment, false);
            tab.addComment(commentOnlyForRec, true);
            date = MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM();
            tab.addComment(commentSecond, false);
        });
        step("Проверка добавления комментариев", () -> {
            tab.checkExistComments(true)
                    .checkCommentCount(3)
                    .checkLastComment(user, false, commentSecond, date);
        });
        step("Проверка сортировки комментариев", () -> {
            listOfCommentFromDB = sql.getSQLComments().getListOfComment(candidate.getId());
            tab.checkSortingComments(listOfCommentFromDB);
        });
    }

    // Тест будет проходить только из Jenkins, т.к. там есть доступ к БД Комментариев
    @Test
    @AllureId("40579")
    @DisplayName("ТК8. Проверка записи комментария в БД с упоминанием пользователя")
    public void checkRecordCommentInBDWithUserMention() {
        commentWithUserMention = "@" + mentionedUser.getLast_name() + " " + mentionedUser.getFirst_name() + " " + comment;
        CommentTab tab = openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(Tabs.COMMENTS)
                .getCommentTab();
        step("Создание комментария", () -> {
            tab.addCommentWithMentionUser(mentionedUser, comment, false);
            date = MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM();
            tab.checkLastComment(user, false, commentWithUserMention, date);
        });
        step("Проверка комментария в БД", () -> {
            tab.checkCommentExistsInDB(candidate, user, mentionedUser, comment);
        });
    }

    @Test
    @AllureId("29195")
    @DisplayName("ТК9. Создания комментария через \"Процессы\"")
    public void createCommentByProcess() {
        step("Подготовка ТД", () -> {
            vacancy = vacancyManager.createVacancy();
            processId = workflowManager.createProcessAddedCommentForCandidate(workflowName, candidate.getId(),vacancy.getId());
            candidateManager.addCandidateToVacancy(candidate, vacancy, user);
            comment = "Тестовый комментарий для проверки ТК 29195 ТК9. Создания комментария через процесс";
            actionSelectionStage = sql.getActionsSelectionStage(PHONE_INTERVIEW.getName());
            sql.setActionsSelectionStage(PHONE_INTERVIEW.getName(), "[{\"skip\":\"1\",\"actions\":\"HRPAC_EVENT\"}]");
        });
        step("Создание комментария через процесс после перевода на этап", () -> {
            openPage(user, CandidateViewPage.class, candidate.getId())
                    .openSelectionStagesPanel()
                    .openStagesOnVacancy(vacancy)
                    .goToStage(PHONE_INTERVIEW, SelectionStageCandidateTab.StageBlock.class)
                    .checkCurrentStage(PHONE_INTERVIEW);
        });
        CommentTab tab = page(CandidateViewPage.class)
                .goToTab(Tabs.COMMENTS)
                .getCommentTab();
        step("Проверка комментария на вкладке", () -> {
            date = MoscowDateAndTimeConverter.formatDDMMYYYY_HHMM();
            tab.checkLastComment(user, false, comment, date);
        });
    }
}
