package ru.t1.consulting.talentforce.tests.ui.candidates.candidateImport.fromFile;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.ResumeTab;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.CandidateValues.DATE_ENTERED;
import static ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage.CandidateValues.LOCATION;
import static ru.t1.consulting.talentforce.pages.elements.table.DocumentTable.DocumentTableColumns.AUTHOR;
import static ru.t1.consulting.talentforce.pages.elements.table.DocumentTable.DocumentTableColumns.DATE_AND_TIME;
import static ru.t1.consulting.talentforce.pages.elements.tabs.candidates.ResumeTab.ResumeValues.ADDED;
import static ru.t1.consulting.talentforce.pages.elements.tabs.candidates.ResumeTab.ResumeValues.RESUME_SOURCE;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.PHONE_NUMBER;

@Ui
@TmsLink("HRCRM-6808")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Импорт кандидатов из файлов")
@DisplayName("Процесс импорта кандидатов из файлов")
public class ImportingCandidateFromFileTest extends BaseTest {

    private UserModel user;
    private String resumeSource;
    private String date;
    private CandidateModel candidate;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        resumeSource = "HH.ru";
        date = MoscowDateAndTimeConverter.formatDDMMYYYY();
    }

    @AfterEach
    public void afterEach() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("722")
    @DisplayName("Процесс импорта кандидатов из файлов")
    public void importingCandidateFromFile() {
        String documentName = "standard_resume.doc";
        openPage(user, CandidatePage.class)
                .addCandidateImport()
                .clickImportType("Групповой импорт резюме")
                .checkElemsOfGroupImport()
                .changeSummarySource(resumeSource)
                .uploadValidDocument("src/test/resources/file/" + documentName)
                .checkButtonActivity("Завершить", true)
                .checkGroupImportExecution(resumeSource)
                .clickComplete();
        candidate = sql.getSQLCandidates().getLastCandidate(user.getId());
        openPage(CandidateViewPage.class, candidate.getId())
                .checkCandidateFio("Дасаев Михаил")
                .checkField(LOCATION, "Барнаул")
                .checkContact(PHONE_NUMBER, "79162053157")
                .checkContact(EMAIL, "kression@yandex.ru")
                .checkField(DATE_ENTERED, date)
                .getResumeTab()
                .checkDesiredPosition("инженер")
                .checkDesiredSalary("30 000.00 ₽")
                .checkField(ADDED, user.getFirst_name())
                .checkField(RESUME_SOURCE, resumeSource);
        step("Проверить Детальный опыт", () -> {
            new ResumeTab.DetailExperience(0)
                    .checkPeriod("01.02.2019", "01.02.2020")
                    .checkDuration("1 год 1 месяц")
                    .checkTextExperience("""
                            Основные обязанности:
                            
                            Разработка конструкторской документации (деталировки, сборочные чертежи и тд.) на основе электрических схем, полученных от отдела разработки, для изготовления электрических и распределительных шкафов под нужды нефтегазовой и горной промышленности.
                            
                            Разработка конструкторской документации    на изготовление пространственных сварных металлоконструкций: блок-контейнеров, комплекта укрытий для мобильной шахтной подъёмной машины и сопутствующие им элементы    (узлы крепления оборудования, рамы, вентиляционные блоки и тд).
                            Работа с листовым металлом.
                            
                            Прочностные расчеты стержневых, рамных конструкций в первом приближении, а так же в системе SW Simulation.
                            Основные применяемые технологии: гибка, лазерный крой, сварка.
                            
                            Разработка базы данных для организации хранения конструкторской документации на языке PHP. С одним из вариантов можно знакомиться здесь""");
            new ResumeTab.DetailExperience(1)
                    .checkPeriod("01.09.2017", "01.07.2018")
                    .checkDuration("11 месяцев")
                    .checkTextExperience("""
                            Разработка конструктивных элементов систем крепления    интерьеров    вертолётов    и автомобилей в среде DS Catia.
                            
                            Разработка КД, МК на оснастки, матрицы;    изделия кузовного интерьера, изготовленные преимущественно из стеклопластика и углеволокна.
                            
                            основные применяемые технологии""");
            new ResumeTab.DetailExperience(2)
                    .checkPeriod("01.06.2014", "01.06.2015")
                    .checkDuration("1 год 1 месяц")
                    .checkTextExperience("Разработка технических заданий    на монтаж и подключение торгового холодильного оборудования, " +
                            "расчет пневмо-гидравлических , однолинейных схем.");
        });
        step("Проверить прикрепление документа (вкладка \"Документы\")", () ->
                page(CandidateViewPage.class)
                        .goToTab(CandidateViewPage.Tabs.DOCUMENTS)
                        .getDocumentTable()
                        .checkCountDocuments(1)
                        .checkDocumentVisible(documentName, true)
                        .checkDocumentField(AUTHOR, documentName, user.getFirst_name())
                        .checkDocumentField(DATE_AND_TIME, documentName, date));
    }
}
