package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.CandidateResumeModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateEditPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.users.UsersViewPage;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.testdata.faker.Fio;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.BasePage.convertDate;
import static ru.t1.consulting.talentforce.pages.BasePage.convertStringToLocalDateTime;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateEditPage.ResumeBlocks.*;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.CandidateValues.LOCATION;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1255")
@Priority(PriorityLevel.VERY_HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Редактирование кандидата")
public class EditingCandidateTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private CandidateResumeModel resume;
    private String dateModified;
    private String firstName;
    private String lastName;
    private String middleName;
    private String fullName;
    private String location;
    private SQL.NameId source;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        resume = sql.getSQLCandidates().getCandidateResume(candidate.getId());

        dateModified = convertStringToLocalDateTime(String.valueOf(candidate.getDate_modified()),
                "yyyy-MM-dd HH:mm:ss.SSSSSS", "dd.MM.yyyy HH:mm", 3);

        Fio fio = gtd.getFullNameAutotest();
        firstName = fio.firstName();
        lastName = fio.lastName();
        middleName = fio.middleName();
        fullName = fio.getFullName();
        location = sql.getRandomCities().getName();
    }

    @AfterEach
    public void clearTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("598")
    @Tag("Smoke")
    @DisplayName("ТК1. Редактирование кандидата")
    public void editingCandidate() {
        openPage(user, HomePage.class);
        openPage(UsersViewPage.class, user.getId());
        CandidateEditPage editPage = openPage(CandidateViewPage.class, candidate.getId())
                .goToEditCandidate();
        step("Проверить элементы страницы редактирования кандидата", () ->
                editPage
                        .checkBreadCrumbs("Кандидаты", candidate.getName(), "Редактирование")
                        .checkButton("Сохранить")
                        .checkButton("Отменить")
                        .checkResumeUploadBlock()
                        .checkPhotoBlock(true)
        );
        step("Проверить предзаполнение полей значениями из карточки кандидата", () ->
                editPage
                        .checkField("Фамилия", candidate.getLast_name())
                        .checkField("Имя", candidate.getFirst_name())
                        .checkField("Отчество", candidate.getMiddle_name())
                        .checkField("Дата рождения", convertDate(String.valueOf(candidate.getBirth_date()), "yyyy-MM-dd", "dd.MM.yyyy"))
                        .checkField("Локация", candidate.getCity())
                        .checkAboutField(resume.getAbout_oneself())
        );
        step("Внести изменения в карточке кандидата и нажать \"Сохранить\"", () ->
                editPage
                        .deletePhoto()
                        .editInputField("Фамилия", lastName)
                        .editInputField("Имя", firstName)
                        .editInputField("Отчество", middleName)
                        .editInputField("Локация", location)
                        .inputAboutField("Баг моего врага - мой друг")
                        .clearSelectField("Тип ожидаемого дохода")
                        .clickSave(true));
        Selenide.sleep(500);
        refreshPage();
        step("Проверить, что в карточке кандидата отображаются новые данные", () ->
                page(CandidateViewPage.class)
                        .checkCandidateFio(fullName)
                        .checkCandidateWithoutPhoto(lastName, firstName)
                        .checkField(LOCATION, location)
                        .getResumeTab()
                        .checkAbsenceOfSalaryType()
                        .checkAboutMe("Баг моего врага - мой друг"));
    }

    @Test
    @AllureId("2460")
    @DisplayName("ТК2. Проверка удаления значения поля \"Желаемая зарплата\"")
    public void checkDeletionValueOfCandidateField() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToEditCandidate()
                .clearInputField("Желаемая зарплата")
                .clickSave(true)
                .getResumeTab()
                .checkDesiredPosition(resume.getSpecialty())
                .checkAbsenceOfSalary();
    }

    @Test
    @AllureId("25170")
    @DisplayName("ТК3. Добавление резюме при его отсутствии")
    public void addResume() {
        step("Подготовка ТД", () ->
                candidate = candidateManager.createCandidateWithoutResume(user.getId()));
        CandidateEditPage candidateEditViewPage = openPage(user, CandidateViewPage.class, candidate.getId())
                .goToEditCandidate()
                .checkNoResume();
        step("Добавить резюме и проверить отображение блоков резюме", () ->
                candidateEditViewPage
                        .addResume()
                        .checkBlock(SALARY_AND_EXP)
                        .checkBlock(DETAIL_EXPERIENCE)
                        .checkBlock(EDUCATION)
                        .checkBlock(LANGUAGE)
                        .checkBlock(TRAINING)
                        .checkBlock(ABOUT_ME)
                        .checkBlock(SKILLS));
        step("Заполнить основную информацию резюме", () ->
                candidateEditViewPage
                        .fillSelectField("Источник резюме", "Linkedin")
                        .fillInputField("Ссылка на резюме", "http://Linkedin.com")
                        .editResumeDateUpd());
        candidateEditViewPage
                .clickSave(true)
                .getResumeTab()
                .checkResumeTabs("Linkedin");
    }

    @Test
    @AllureId("25171")
    @Tag("Smoke")
    @DisplayName("ТК4. Проверка табгруппы")
    public void checkResumeTabs() {
        List<String> resumeList = new ArrayList<>(List.of("GlobalCareer"));
        step("Подготовка ТД", () -> {
            for (int i = 0; i < 10; i++) {
                SQL.NameId source = sql.getSourceCandidate();
                resumeList.add(0, source.getName());
                candidateManager.addResume(candidate.getId(), user.getId(), source.getId(), i);
            }
        });
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToEditCandidate()
                .checkResumeTabs(resumeList)
                .switchToOldestResume()
                .checkField("Источник резюме", "GlobalCareer");
    }

    @Test
    @AllureId("25174")
    @Tag("Smoke")
    @DisplayName("ТК5. Удаление резюме")
    public void deleteResume() {
        step("Подготовка ТД", () -> {
            source = sql.getSourceCandidate();
            candidateManager.addResume(candidate.getId(), user.getId(), source.getId(), 1);
        });
        CandidateEditPage candidateEdit = openPage(user, CandidateViewPage.class, candidate.getId())
                .goToEditCandidate();
        candidateEdit
                .checkResumeTabs(source.getName(), "GlobalCareer")
                .clickDeleteActiveResumeTab()
                .checkText("Подтвердите удаление резюме " + source.getName() + " из карточки кандидата " + candidate.getName())
                .checkButtonVisible("Удалить")
                .closeWindow()
                .checkVisible(false);
        candidateEdit
                .checkResumeTabs(source.getName(), "GlobalCareer")
                .deleteActiveResumeTab(source.getName())
                .checkResumeTabs("GlobalCareer");
    }
}
