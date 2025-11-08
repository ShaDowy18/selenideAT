package ru.t1.consulting.talentforce.tests.ui.candidates.candidateImport.fromTable;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-6140")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из таблицы")
@DisplayName("Проверка сохранения значений в справочниках")
public class SavingValuesInDirectoryWhenImportingTest extends BaseTest {

    int countTag;
    private UserModel user;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        countTag = sql.getCountTag("Резерв");
        sql.deleteSources("hh.test");
        sql.deleteTag("supernewtagForTest");
    }


    @AfterEach
    public void afterEach() {
        candidateManager.deleteAllCandidatesOfUser(user);
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("679")
    @DisplayName("ТК. Проверка сохранения значений в справочниках")
    public void savingValuesInDirectoryWhenImporting() {
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Импорт через шаблон")
                .checkElemsOfTemplateImport()
                .uploadValidDocument("src/test/resources/file/import_from_table/Candidates_for_import_valuesTest.xlsx")
                .clickFurther()
                .checkButtonActivity("Завершить", true);
        step("Проверить, что значения, которые различались только по регистру, не добавлены в систему", () -> {
            assertThat(sql.getCountSources("архив")).isEqualTo(0);
            assertThat(sql.getCountTag("Резерв")).isEqualTo(countTag);
        });
        step("Проверить, что значения, которых не было в системе, добавлены", () -> {
            assertThat(sql.getCountSources("hh.test")).isGreaterThan(0);
            assertThat(sql.getCountTag("supernewtagForTest")).isGreaterThan(0);
        });
    }
}
