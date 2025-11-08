package ru.t1.consulting.talentforce.tests.ui.catalogs.selectionStagesTemplate;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.StageTemplatesEditViewPage;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.util.List;

import static com.codeborne.selenide.Selenide.page;
import static com.codeborne.selenide.Selenide.refresh;
import static io.qameta.allure.Allure.step;
import static java.util.Arrays.asList;
import static ru.t1.consulting.talentforce.pages.administrationPanel.References.StageTemplatesEditViewPage.SelectionStageTemplateColumn.UNUSED_STAGES;
import static ru.t1.consulting.talentforce.pages.administrationPanel.References.StageTemplatesEditViewPage.SelectionStageTemplateColumn.USED_STAGES;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow.ResponsibleUser;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow.ResponsibleUser.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.ADDED;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.PHONE_INTERVIEW;
import static ru.t1.consulting.talentforce.utils.extentions.UiTestExtension.idRoleAutoRecruiter;

@Ui
@Tag("SLA")
@Owner("slavrentev")
@TmsLink("HRCRM-13096")
@Priority(PriorityLevel.HIGH)
@Epic("Справочники")
@Feature("Шаблоны этапов подбора")
@DisplayName("Настройка этапов подбора (SLA)")
public class SettingUpSLATest extends BaseTest {

    private final int days = 10;
    private UserModel admin;
    private UserModel user;
    private String stageTemplateId;
    private List<String> listEmailTemplates;
    private StageTemplatesEditViewPage stageTemplatesEditViewPage;

    @BeforeEach
    public void setUp() {
        admin = userManager.createAdmin();
        user = userManager.createUser(idRoleAutoRecruiter);
        stageTemplateId = vacancyManager.createStageTemplate("test_sla_26517");
        listEmailTemplates = sql.getListEmailTemplatesWithType("email");
        stageTemplatesEditViewPage = openPage(user, StageTemplatesEditViewPage.class, stageTemplateId);
    }

    @AfterEach
    public void cleanUp() {
        userManager.deleteUser(user);
        userManager.deleteUser(admin);
        vacancyManager.deleteStageTemplate(stageTemplateId);
    }

    @Test
    @AllureId("26517")
    @DisplayName("ТК1. Отображение элементов поп-апа")
    public void displayingPopupElements() {
        stageTemplatesEditViewPage
                .clickSettingUpStageSLA(ADDED)
                .checkSwitcherSLA(false)
                .setSwitcherSLA(true);
        step("Проверить появление новых элементов ", () ->
                page(SettingUpStageModalWindow.class)
                        .checkTimeToCompleteStage(1)
                        .checkResponsible(asList(ResponsibleUser.values()), 1)
                        .checkEmailTemplate(listEmailTemplates, 1)
                        .checkAddResponsibleButton(true)
        );
    }

    @Test
    @AllureId("26698")
    @DisplayName("ТК2. Проверка применения настроек")
    public void checkApplyingSettingSLA() {
        stageTemplatesEditViewPage
                .clickSettingUpStageSLA(ADDED)
                .setSwitcherSLA(true);
        step("Изменить значение поля \"Время на прохождение этапа (рабочие дни)\"", () ->
                page(SettingUpStageModalWindow.class)
                        .inputTimeToCompleteStage(days)
                        .increaseTimeToComplete(1)
                        .decreaseTimeToComplete(1)
        );
        page(SettingUpStageModalWindow.class)
                .selectResponsible(AUTHOR, 1)
                .selectEmailTemplate(listEmailTemplates.get(0), 1)
                .save()
                .checkTimeOnStage(ADDED, days, true);
    }

    @Test
    @AllureId("26699")
    @DisplayName("ТК3. Добавление ответственного")
    public void addResponsible() {
        stageTemplatesEditViewPage
                .clickSettingUpStageSLA(ADDED)
                .setSwitcherSLA(true);
        page(SettingUpStageModalWindow.class)
                .selectResponsible(AUTHOR, 1)
                .selectEmailTemplate(listEmailTemplates.get(0), 1);
        step("Добавить нового ответственного", () ->
                page(SettingUpStageModalWindow.class)
                        .clickAddResponsibleButton()
                        .checkResponsible(List.of(DIRECTOR, PROJECT_DIRECTOR, LINE_MANAGER, RECRUITER), 2)
                        .checkEmailTemplate(listEmailTemplates, 2)
                        .checkDeleteResponsibleButton(true)
        );
        step("Удалить 2-ого ответственного", () ->
                page(SettingUpStageModalWindow.class)
                        .deleteResponsible(2)
                        .checkResponsible(false, 2)
                        .checkEmailTemplate(false, 2)
                        .checkDeleteResponsibleButton(false)
        );
        step("Добавить 2-ого ответственного", () ->
                page(SettingUpStageModalWindow.class)
                        .clickAddResponsibleButton()
                        .selectResponsible(DIRECTOR, 2)
                        .selectEmailTemplate(listEmailTemplates.get(0), 2)
                        .save()
        );
        step("Проверить сохранение всех ответственных", () -> {
            stageTemplatesEditViewPage.clickSettingUpStageSLA(ADDED)
                    .checkResponsible(AUTHOR, 1)
                    .checkEmailTemplate(listEmailTemplates.get(0), 1)
                    .checkResponsible(DIRECTOR, 2)
                    .checkEmailTemplate(listEmailTemplates.get(0), 2);
        });
    }

    @Test
    @AllureId("26697")
    @Disabled("Невозможно автоматизировать dragAndDrop при переносе этапа другую колонку")
    @DisplayName("ТК4. Сброс настроек этапа при переносе в колонку \"Неиспользуемые этапы\"")
    public void transferStageToUnusedColumn() {
        step("Подготовка данных: настройка этапа", () -> {
            sql.getSQLSelectionStage().setSLATimeOnStage(stageTemplateId, PHONE_INTERVIEW, AUTHOR, sql.getEmailTemplateIdForSla(), days);
            new Recovery(admin).clearRedisCache();
            refresh();
        });
        step("Убрать этап \"" + PHONE_INTERVIEW.getName() + "\" из шаблона", () -> {
            stageTemplatesEditViewPage
                    .checkTimeOnStage(PHONE_INTERVIEW, days, true)
                    .moveStageToColumn(stageTemplateId, PHONE_INTERVIEW, UNUSED_STAGES);
            new Recovery(admin).clearRedisCache();
            refresh();
            stageTemplatesEditViewPage
                    .clickSave();
            openPage(StageTemplatesEditViewPage.class, stageTemplateId)
                    .checkTimeOnStage(PHONE_INTERVIEW, days, false)
                    .checkSettingUpStageSLA(PHONE_INTERVIEW, false);
        });
        step("Вернуть этап \"" + PHONE_INTERVIEW.getName() + "\" в шаблон", () -> {
            stageTemplatesEditViewPage
                    .moveStageToColumn(stageTemplateId, PHONE_INTERVIEW, USED_STAGES);
            new Recovery(admin).clearRedisCache();
            refresh();
            stageTemplatesEditViewPage
                    .checkSettingUpStageSLA(PHONE_INTERVIEW, true)
                    .checkTimeOnStage(PHONE_INTERVIEW, days, false)
                    .clickSettingUpStageSLA(PHONE_INTERVIEW);
            step("Установленные значения не сохранились", () ->
                    page(SettingUpStageModalWindow.class).checkDefaultValue());
        });
    }


    @Test
    @AllureId("26700")
    @DisplayName("ТК5. Отмена изменений настройки этапа")
    public void cancelStageSettingChanges() {
        stageTemplatesEditViewPage
                .clickSettingUpStageSLA(ADDED)
                .setSwitcherSLA(true);
        step("Заполнить все поля", () -> {
            page(SettingUpStageModalWindow.class)
                    .inputTimeToCompleteStage(days)
                    .selectResponsible(AUTHOR, 1)
                    .selectEmailTemplate(listEmailTemplates.get(0), 1);
        });
        page(SettingUpStageModalWindow.class)
                .cancel()
                .checkTimeOnStage(ADDED, days, false)
                .clickSettingUpStageSLA(ADDED);
        step("Установленные ранее значения не сохранились", () ->
                page(SettingUpStageModalWindow.class).checkDefaultValue());
    }
}
