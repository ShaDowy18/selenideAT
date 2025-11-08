package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateEditPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-1931")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Создание кандидата")
@Story("Негативные проверки")
public class CreateCandidateNegativeTest extends BaseTest {

    private UserModel user;

    @BeforeEach
    public void preparedTD() {
        user = userManager.createUser();
        userManager.setRole(user, UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void clearTD() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("629")
    @DisplayName("ТК. Проверка негативных значений при создании кандидата")
    public void negativeVerificationWhenCreateCandidate() {
        openPage(user, CandidatePage.class)
                .addCandidateManual()
                .clickSave(false);
        page(CandidateEditPage.class)
                .addResume()
                .checkHighlightingAllRequiredField()
                .checkInvalidValue();
    }
}
