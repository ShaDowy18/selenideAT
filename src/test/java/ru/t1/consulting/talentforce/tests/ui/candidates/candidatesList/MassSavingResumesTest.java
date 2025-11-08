package ru.t1.consulting.talentforce.tests.ui.candidates.candidatesList;

import com.codeborne.selenide.DownloadOptions;
import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Alert;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.SavingResumeModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.io.File;
import java.util.List;

import static com.codeborne.selenide.FileDownloadMode.FOLDER;
import static com.codeborne.selenide.Selenide.page;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-9229")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Список кандидатов")
@DisplayName("Массовое сохранение резюме")
public class MassSavingResumesTest extends BaseTest {

    //todo добавить генерацию шаблона для сохранения резюме
    private final String templateName = sql.getRandomPDFTemplate().getName();//"Шаблон резюме. Тест шрифта";
    private UserModel user;
    private UserModel admin;
    private CandidateModel candidate1;
    private CandidateModel candidate2;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate1 = candidateManager.createCandidate(user);
        candidate2 = candidateManager.createCandidate(user);
        admin = userManager.createAdmin();
        new Recovery(admin).clearRedisCache();
    }

    @AfterEach
    public void cleanTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate1);
        candidateManager.deleteCandidate(candidate2);
        userManager.deleteUser(admin);
    }

    @Test
    @AllureId("1189")
    @Tag("Smoke")
    @DisplayName("ТК1. Сохранение резюме в формате docx (проверка скаченного архива)")
    public void savingResumeInDocxFormatCheckArchive() {
        openPage(user, CandidatePage.class)
                .clickMassSelectButton()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        SavingResumeModalWindow savingResume = page(CandidatePage.class)
                .massSavingResume()
                .checkActiveFormat("pdf")
                .setActiveFormat("docx")
                .setResumeTemplate(templateName);
        File doc = RegularButton.byText("Сохранить", savingResume.getSelf()).getSelf()
                .download(DownloadOptions.using(FOLDER).withTimeout(30000)
                        .withAction(((driver, webElement) -> {
                            webElement.click();
                            page(CandidatePage.class)
                                    //todo в новом дизайне пока не реализовано своричивание/разворачивание попапа сохранения резюме
//                            .checkTextSavingResume()
//                            .collapseSavingResumePopup()
//                            .expandSavingResumePopup()
                                    .checkTextSavingResume();
                        })));
        new Alert().checkStatus(true).checkText("Резюме кандидатов сохранены на вашем устройстве");
        List<String> resumeNames = getFilesNameFromArchive(doc);
        assertThat(resumeNames.size()).isEqualTo(2);
        assertThat(resumeNames.get(0)).contains(".docx");
    }

    @Test
    @AllureId("1188")
    @Tag("Smoke")
    @DisplayName("ТК2. Сохранение резюме в формате pdf (проверка скаченного архива)")
    public void savingResumeInPdfFormatCheckArchive() {
        openPage(user, CandidatePage.class)
                .clickMassSelectButton()
                .selectRow(candidate1.getName());
        SavingResumeModalWindow savingResume = page(CandidatePage.class)
                .massSavingResume()
                .checkActiveFormat("pdf")
                .setResumeTemplate(templateName);
        File doc = RegularButton.byText("Сохранить", savingResume.getSelf())
                .getSelf()
                .download(DownloadOptions.using(FOLDER).withTimeout(30000)
                        .withAction(((driver, webElement) -> {
                            webElement.click();
                            page(CandidatePage.class)
//                            .checkTextSavingResume()
//                            .collapseSavingResumePopup()
//                            .expandSavingResumePopup()
                                    .checkTextSavingResume();
                        })));
        new Alert().checkStatus(true).checkText("Резюме кандидатов сохранены на вашем устройстве");
        List<String> resumeNames = getFilesNameFromArchive(doc);
        assertThat(resumeNames.size()).isEqualTo(1);
        assertThat(resumeNames.get(0)).contains(".pdf");
    }

    @Test
    @AllureId("1191")
    @DisplayName("ТК3. Отмена сохранения резюме на этапе выбора параметром ")
    public void cancelSavingResume() {
        openPage(user, CandidatePage.class)
                .clickMassSelectButton()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatePage.class)
                .massSavingResume()
                .clickButtonCancel();
    }

    @Test
    @AllureId("1240")
    @DisplayName("ТК4. Прерывание процесса сохранения резюме")
    public void cancelProcessSavingResume() {
        openPage(user, CandidatePage.class)
                .clickMassSelectButton()
                .selectRow(candidate1.getName())
                .selectRow(candidate2.getName());
        page(CandidatePage.class)
                .massSavingResume()
                .checkActiveFormat("pdf")
                .setActiveFormat("docx")
                .setResumeTemplate(templateName)
                .clickButtonSave()
                .clickButtonCanselSavingProcess();
    }

}
