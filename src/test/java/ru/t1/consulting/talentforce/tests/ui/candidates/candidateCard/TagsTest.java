package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.TagType.GLOBAL_TAG;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.TagType.PRIVATE_TAG;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-1540")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Работа с тегами в карточке кандидата")
public class TagsTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;
    private String tagGlobal;
    private String tagPrivate;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        tagGlobal = "общий" + candidate.getCandidates_number();
        tagPrivate = "личный" + candidate.getCandidates_number();
    }

    @AfterEach
    public void clearTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        sql.deleteTag(tagGlobal);
        sql.deleteTag(tagPrivate);
    }

    @Test
    @AllureId("603")
    @Tag("Smoke")
    @DisplayName("ТК1. Работа с тегами в карточке кандидата")
    public void tagsWork() {
        openPage(user, CandidateViewPage.class, candidate.getId())
                .addTag(tagGlobal, GLOBAL_TAG, true)
                .checkAddingTag(tagGlobal, GLOBAL_TAG)
                .addTag(tagPrivate, PRIVATE_TAG, true)
                .checkAddingTag(tagPrivate, PRIVATE_TAG)
                .deleteTag(tagPrivate)
                .deleteTag(tagGlobal)
                .addTag(tagPrivate, PRIVATE_TAG, false)
                .checkAddingTag(tagPrivate, PRIVATE_TAG)
                .addTag(tagGlobal, GLOBAL_TAG, false)
                .checkAddingTag(tagGlobal, GLOBAL_TAG);
    }
}
