package ru.t1.consulting.talentforce.tests.ui.candidates.candidatesList.filters;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.CandidateTable;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow.CandidateFiller.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.SQL.SQL.HrpacModule.HRPAC_CANDIDATES;

@Ui
@TmsLink("HRCRM-1820")
@Owner("slavrentev")

@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Список кандидатов")
@DisplayName("Фильтры")
@Story("Шаблон фильтра")
public class FilterTemplateTest extends BaseTest {

    private CandidateModel candidate;
    private UserModel user;
    private CandidatePage candidatePage;
    private String nameTemplate;
    private List<String> listResult;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
        nameTemplate = candidate.getName();
        sql.createFilterTemplate(nameTemplate, HRPAC_CANDIDATES, user.getId());
        listResult = sql.getSQLCandidates()
                .getListCandidatesByTwoFilter(LAST_NAME, candidate.getLast_name(), LOCATION_CANDIDATE, candidate.getCity());
        candidatePage = openPage(user, CandidatePage.class)
                .checkHeader();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        candidateManager.deleteCandidate(candidate);
        sql.deleteFilterTemplate(user.getId());
    }

    @Test
    @AllureId("624")
    @DisplayName("ТК1. Создание шаблона")
    public void createFilterTemplate() {
        candidatePage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(LAST_NAME, candidate.getLast_name())
                .setValue(LOCATION_CANDIDATE, candidate.getCity())
                .saveTemplate(nameTemplate, true)
                .checkCurrentFieldValue(TEMPLATE, nameTemplate)
                .checkCurrentFieldValue(LAST_NAME, candidate.getLast_name())
                .checkCurrentFieldValue(LOCATION_CANDIDATE, candidate.getCity())
                .checkButtonClickable("Сбросить", true)
                .clickButton("Применить");
        candidatePage.checkActiveFilterIcon(true)
                .getCandidateTable()
                .checkListValues(CandidateTable.CandidateTableColumns.FULL_NAME, listResult);
    }

    @Test
    @AllureId("2430")
    @DisplayName("ТК2. Редактирование шаблона")
    public void editFilterTemplate() {
        candidatePage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(TEMPLATE, nameTemplate)
                .setValue(FULL_NAME, "Перезаписать шаблон")
                .saveTemplate(nameTemplate, false)
                .checkCurrentFieldValue(TEMPLATE, nameTemplate)
                .checkCurrentFieldValue(FULL_NAME, "Перезаписать шаблон")
                .setValue(FULL_NAME, "Сохранить шаблон как новый")
                .saveTemplate("Новый шаблон", true)
                .checkCurrentFieldValue(TEMPLATE, "Новый шаблон")
                .checkCurrentFieldValue(FULL_NAME, "Сохранить шаблон как новый");
    }

    @Test
    @AllureId("2431")
    @DisplayName("ТК3. Удаление шаблона")
    public void deleteFilterTemplate() {
        candidatePage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(TEMPLATE, nameTemplate)
                .checkCurrentFieldValue(TEMPLATE, nameTemplate)
                .checkCurrentFieldValue(FULL_NAME, "1") //хардкод в созданном шаблоне
                .deleteTemplate(nameTemplate)
                .checkCurrentFieldValue(TEMPLATE, "");
    }

    @Test
    @AllureId("1362")
    @DisplayName("ТК4. Проверка сохранения состояния")
    public void checkSaveCondition() {
        candidatePage.checkActiveFilterIcon(false)
                .clickButtonFilter()
                .setValue(FIRST_NAME, candidate.getFirst_name())
                .setValue(LAST_NAME, candidate.getLast_name())
                .clickButton("Сохранить как шаблон")
                .inputText("Название шаблона", "Шаблон АТ")
                .clickButton("Сбросить")
                .checkButtonClickable("Сбросить", false);
        page(FilterModalWindow.class)
                .setValue(LOCATION_CANDIDATE, candidate.getCity())
                .setValue(LAST_WORK, candidate.getLast_work())
                .checkButtonClickable("Сохранить", false);
        page(FilterModalWindow.class)
                .setValue(NAME_TEMPLATE, "Шаблон АТ")
                .clickButton("Сохранить")
                .clickButton("Применить");

        candidatePage.checkActiveFilterIcon(true)
                .clickButtonFilter()
                .checkCurrentFieldValue(TEMPLATE, "Шаблон АТ")
                .checkCurrentFieldValue(LOCATION_CANDIDATE, candidate.getCity())
                .checkCurrentFieldValue(LAST_WORK, candidate.getLast_work())
                .clickButton("Сохранить как шаблон", FilterModalWindow.class)
                .checkRadioButton("Перезаписать", true)
                .checkRadioButton("Сохранить как новый", true)
                .setRadioButton("Перезаписать")
                .checkFieldsClickable(List.of("Название шаблона"), false)
                .setValue(LAST_NAME, candidate.getLast_name())
                .clickButton("Сохранить")
                .clickButton("Применить");

        candidatePage.checkActiveFilterIcon(true)
                .clickButtonFilter()
                .checkCurrentFieldValue(TEMPLATE, "Шаблон АТ")
                .checkCurrentFieldValue(LOCATION_CANDIDATE, candidate.getCity())
                .checkCurrentFieldValue(LAST_WORK, candidate.getLast_work())
                .setValue(LAST_NAME, candidate.getLast_name())
                .clickButton("Сохранить как шаблон", FilterModalWindow.class)
                .setRadioButton("Сохранить как новый")
                .setValue(NAME_TEMPLATE, "Новый шаблон АТ")
                .setValue(FIRST_NAME, candidate.getFirst_name())
                .clickButton("Сохранить")
                .clickButton("Применить");

        candidatePage.checkActiveFilterIcon(true)
                .clickButtonFilter()
                .checkCurrentFieldValue(TEMPLATE, "Новый шаблон АТ")
                .checkCurrentFieldValue(LOCATION_CANDIDATE, candidate.getCity())
                .checkCurrentFieldValue(LAST_WORK, candidate.getLast_work())
                .checkCurrentFieldValue(LAST_NAME, candidate.getLast_name())
                .checkCurrentFieldValue(FIRST_NAME, candidate.getFirst_name())
                .clearFieldTemplate()
                .checkCurrentFieldValue(LOCATION_CANDIDATE, "")
                .checkCurrentFieldValue(LAST_WORK, "")
                .checkCurrentFieldValue(LAST_NAME, "")
                .checkCurrentFieldValue(FIRST_NAME, "")
                .deleteTemplate("Новый шаблон АТ");
    }
}
