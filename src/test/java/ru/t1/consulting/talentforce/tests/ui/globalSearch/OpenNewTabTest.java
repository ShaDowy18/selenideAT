package ru.t1.consulting.talentforce.tests.ui.globalSearch;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.GlobalSearchPage;
import ru.t1.consulting.talentforce.pages.HomePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Owner("svfedorov")
@Epic("Глобальный поиск")
@Feature("Открытие карточки кандидата в новом окне")
@DisplayName("Открытие карточки кандидата в новом окне")
public class OpenNewTabTest extends BaseTest {

    private static UserModel user;
    private static CandidateModel candidate;
    private HomePage homePage;


    @BeforeAll
    public static void setUp() {
        user = userManager.createUser(idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
    }

    @AfterAll
    public static void clean() {
        candidateManager.deleteCandidate(candidate);
        userManager.deleteUser(user);
    }

    @BeforeEach
    @Step("Предусловия теста")
    public void openHomePage() {
        homePage = openPage(user, HomePage.class);
    }

    @Test
    @AllureId("25483")
    @DisplayName("Открытие карточки кандидата в новом окне")
    public void checkTransitionToCandidateCard() {
        homePage.openNavigationSidebar()
                .search(candidate.getFirst_name() + " " + candidate.getMiddle_name())
                .checkVisiblePage()
                .getResultTable()
                .clickCandidateRow(candidate.getName());
        Selenide.switchTo().window(1);
        Selenide.sleep(5000);
        page(CandidateViewPage.class).checkBreadCrumbs("Кандидаты", candidate.getName());
        Selenide.closeWindow();
        Selenide.switchTo().window(0);
        page(GlobalSearchPage.class)
                .getResultTable()
                .middleClickCandidateRow(candidate.getName());
        Selenide.switchTo().window(1);
        page(CandidateViewPage.class).checkBreadCrumbs("Кандидаты", candidate.getName());
    }
}
