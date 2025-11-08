package ru.t1.consulting.talentforce.tests.ui.candidates.candidateImport.fromTable;

import io.qameta.allure.*;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@TmsLink("HRCRM-6139")
@Owner("atsurupa")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из таблицы")
@DisplayName("Проверка загрузки кандидатов с первой строки")
public class ImportCandidateFromFirstLineTest extends BaseTest {

    private UserModel user;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    public void afterEach() {
        candidateManager.deleteAllCandidatesOfUser(user);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("680")
    @Issue("HRCRM-10597") //FRONT. Переименовать текст в попапах импорта
    @DisplayName("Проверка загрузки кандидатов с первой строки")
    public void importCandidateFromFirstLine() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .checkElemsOfTemplateImport()
                .uploadValidDocument("src/test/resources/file/import_from_table/Candidates_for_import_withoutFirstLine.xlsx")
                .activeSwitchImportFirstLine(true)
                .clickFurther()
                .clickComplete();
        List<CandidateModel> candidates = sql.getSQLCandidates().getLastCandidates(user.getId());
        assertThat(candidates).hasSize(2);
        Assertions.assertThat(List.of("Автотестовый_1 ИмпортТест Тест Документа 1", "Автотестовый_2 ИмпортТест Тест Документа 2"))
                .containsAll(List.of(candidates.get(0).getName(), candidates.get(1).getName()));
    }
}
