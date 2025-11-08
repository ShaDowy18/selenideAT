package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.sendingEmail;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;


@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1932")
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Отправка письма из карточки кандидата")
@Story("Негативные проверки")
public class SendingLetterNegativeTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;

    @BeforeEach
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
    }

    @AfterEach
    public void settingEmail() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        userManager.enableOutboundEmail(user.getUser_name(), true);
    }

    @Test
    @AllureId("630")
    @DisplayName("ТК1. Проверка негативного сценария отправки email без настроенной исходящей почты")
    public void checkSendingEmailWithOutboundEmail() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickSendEmail(false)
                .checkErrorMessage();
    }

    @Test
    @AllureId("518")
    @DisplayName("ТК2. Проверка валидации полей при отправки email с настроенной исходящей почты")
    public void checkNegativeSendingEmail() {
        step("Подготовка ТД: настройка исходящей почты", () -> userManager.configureOutboundEmail(user));
        step("Шаг 1: проверка выделения обязательный полей цветом", () ->
                openPage(user, CandidateViewPage.class, candidate.getId())
                        .clickSendEmail()
                        .setFieldValue("Кому", "")
                        .setFieldValue("Тема", "")
                        .checkNegativeFieldHigHighlighting("Кому")
                        .checkNegativeFieldHigHighlighting("Тема")
                        .clickSend(false));
    }

    @Test
    @AllureId("2432")
    @DisplayName("ТК3. Проверка негативного сценария добавления вложения к письму")
    public void checkNegativeDocumentAttachment() {
        step("Подготовка ТД: настройка исходящей почты", () -> userManager.configureOutboundEmail(user));
        openPage(user, CandidateViewPage.class, candidate.getId())
                .clickSendEmail()
                .attachFile("src/test/resources/file/38mb-file.docx", false)
                .attachFile("src/test/resources/file/19mb-file.docx", true)
                .checkCountOfAttachedFile(1)
                .attachFile("src/test/resources/file/15mb-file.docx", false)
                .checkCountOfAttachedFile(1);

    }
}
