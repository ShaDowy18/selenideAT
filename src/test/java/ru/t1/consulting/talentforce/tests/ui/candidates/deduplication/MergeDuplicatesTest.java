package ru.t1.consulting.talentforce.tests.ui.candidates.deduplication;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.administration.Scheduler;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.candidates.duplication.ComparingDuplicatesPage;
import ru.t1.consulting.talentforce.pages.components.shadow.ShadowModal;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.DuplicateTableInTab;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.CandidateValues.LOCATION;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("svfedorov")
@TmsLink("HRCRM-13788")
@Epic("Кандидаты")
@Feature("Дедупликация")
@DisplayName("Дубли")
@Story("Поиск дублей")
public class MergeDuplicatesTest extends BaseTest {

    private CandidateModel candidate;
    private CandidateModel duplicate;
    private VacancyModel vacancy1;
    private VacancyModel vacancy2;
    private UserModel user;

    @BeforeEach
    public void createTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        vacancy1 = vacancyManager.createVacancy(user);
        vacancy2 = vacancyManager.createVacancy(user);
        candidate = candidateManager.createCandidateModel();
        String email = gtd.generateRealEmail(String.valueOf(candidate.getCandidates_number()));
        candidateManager.addMeanOfCommunication(candidate, EMAIL, email);
        duplicate = candidateManager.createCandidateModel();
        String candidateId = openPage(user, CandidatePage.class)
                .addCandidateManual()
                .fillInputField("Фамилия", candidate.getLast_name())
                .fillInputField("Имя", candidate.getFirst_name())
                .fillInputField("Отчество", candidate.getMiddle_name())
                .fillInputField("Локация", candidate.getCity())
                .addCommunication("Почта", email)
                .clickSave(true)
                .goToTab(CandidateViewPage.Tabs.COMMENTS)
                .getCommentTab().addComment("Тестовый комментарий!", false)
                .getIdFromUrl();
        candidate.setId(candidateId);
        openPage(CandidatePage.class)
                .addCandidateManual()
                .fillInputField("Фамилия", duplicate.getLast_name())
                .fillInputField("Имя", duplicate.getFirst_name())
                .fillInputField("Отчество", duplicate.getMiddle_name())
                .addCommunication("Почта", email)
                .clickSave(false);
        String duplicateId = page(ComparingDuplicatesPage.class)
                .checkHeader("Кандидаты", duplicate.getName(), "Сравнить дубли")
                .clickSave()
                .getIdCandidateFromUrl();
        duplicate.setId(duplicateId);
        candidateManager.addTelegramMessage(candidate.getId(), ("Тестовое сообщение Telegram!"), 1, candidate.getCreated_by(), 0);
        String skill = sql.getSQLVacancies().getListKeySkillOnVacancy(vacancy1.getId()).get(0);
        UserModel admin = userManager.createAdmin();
        step("Генерация \"IR Вопросов\"", () -> {
            sql.addIRQuestion(SQL.QuestionType.LINE_ANSWER, skill, vacancy1.getAssigned_user_id());
            sql.addIRQuestion(SQL.QuestionType.BOOL_ANSWER, skill, vacancy1.getAssigned_user_id());
            sql.addIRQuestion(SQL.QuestionType.MULTIENUM_ANSWER, skill, vacancy1.getAssigned_user_id());
            sql.addIRQuestion(SQL.QuestionType.SCALE_ANSWER, skill, vacancy1.getAssigned_user_id());
            sql.addIRQuestion(SQL.QuestionType.DATE_ANSWER, skill, vacancy1.getAssigned_user_id());
            sql.addIRQuestion(SQL.QuestionType.DATETIME_ANSWER, skill, vacancy1.getAssigned_user_id());
            new CandidateVacancyApi(admin).addCandidateToVacancy(candidate.getId(), vacancy1.getId());
        });
        candidateManager.addCandidateToVacancy(duplicate, vacancy2);
        new Scheduler(admin).searchDuplicates();
        userManager.deleteUser(admin);
    }

    @AfterEach
    public void clearTD() {
        candidateManager.deleteCandidate(candidate);
        candidateManager.deleteCandidate(duplicate);
        vacancyManager.deleteVacancy(vacancy1);
        vacancyManager.deleteVacancy(vacancy2);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("27773")
    @DisplayName("Объединение дублей в ручном режиме из вкладки Дубли")
    public void mergeDuplicatesFromTab() {
        openPage(CandidateViewPage.class, candidate.getId())
                .goToTab(CandidateViewPage.Tabs.DUPLICATES)
                .getDuplicatesTab()
                .getDuplicateTable()
                .clickLinkRow(DuplicateTableInTab.DuplicateTableColumns.ACTION.getName(),
                        ComparingDuplicatesPage.class, duplicate.getLast_name())
                .clickMerge();
        ShadowModal.byTitle("Объединить кандидатов?")
                .checkText("При объединении, данные будут перенесены в основного кандидата")
                .clickButton("Подтвердить");
        Selenide.sleep(1000);

        step("Проверить основную информацию по кандидату", () ->
                page(CandidateViewPage.class)
                        .checkCandidateFio(candidate)
                        .checkField(LOCATION, candidate.getCity())
                        .checkContact(CandidateManager.MeansOfCommunication.PHONE_NUMBER,
                                sql.getSQLCandidates().getValueCommunication(candidate.getId(),
                                        CandidateManager.MeansOfCommunication.PHONE_NUMBER))
        );
        step("Проверить отображение элементов панели  \"Этапы подбора\" (список вакансий)", () ->
                page(CandidateViewPage.class)
                        .openSelectionStagesPanel()
                        .checkVacancy(candidate, vacancy1, ADDED)
                        .checkVacancy(candidate, vacancy2, ADDED)
        );
        step("Проверить флаг deleted в БД у дубля и записи дубля", () -> {
                    assertThat(sql.getSQLCandidates().getDeleteFieldCandidate(duplicate.getId())).isTrue();
                    assertThat(sql.getSQLCandidates().getDuplicateDeleteFlag(duplicate, candidate)).isTrue();
                }
        );
    }

    @Test
    @AllureId("27774")
    @DisplayName("Объединение дублей в ручном режиме из списка дублей")
    public void mergeDuplicatesFromPage() {
        openPage(user, ComparingDuplicatesPage.class, duplicate.getId(), candidate.getId())
                .clickMerge();
        ShadowModal.byTitle("Объединить кандидатов?")
                .checkText("При объединении, данные будут перенесены в основного кандидата")
                .clickButton("Подтвердить");

        step("Проверить основную информацию по кандидату", () ->
                page(CandidateViewPage.class)
                        .checkCandidateFio(candidate)
                        .checkField(LOCATION, candidate.getCity())
                        .checkContact(CandidateManager.MeansOfCommunication.PHONE_NUMBER,
                                sql.getSQLCandidates().getValueCommunication(duplicate.getId(),
                                        CandidateManager.MeansOfCommunication.PHONE_NUMBER))
        );
        step("Проверить отображение элементов панели  \"Этапы подбора\" (список вакансий)", () ->
                page(CandidateViewPage.class)
                        .openSelectionStagesPanel()
                        .checkListVacancy(vacancy1.getName(), vacancy2.getName())
                        .checkVacancy(candidate, vacancy1, ADDED)
                        .checkVacancy(candidate, vacancy2, ADDED)
        );
        step("Проверить флаг deleted в БД у дубля и записи дубля", () -> {
                    assertThat(sql.getSQLCandidates().getDeleteFieldCandidate(duplicate.getId())).isTrue();
                    assertThat(sql.getSQLCandidates().getDuplicateDeleteFlag(duplicate, candidate)).isTrue();
                }
        );
    }
}
