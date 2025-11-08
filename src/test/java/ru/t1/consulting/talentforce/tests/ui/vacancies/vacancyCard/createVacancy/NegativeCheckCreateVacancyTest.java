package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.createVacancy;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Assignee;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage.VacancyFormField.*;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;


@Ui
@Owner("atsurupa")
@Assignee("slavrentev")
@TmsLink("HRCRM-2225")
@Priority(PriorityLevel.MEDIUM)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Создание вакансии")
@Story("Негативные проверки")
public class NegativeCheckCreateVacancyTest extends BaseTest {

    private UserModel user;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
    }

    @Test
    @AllureId("641")
    @DisplayName("ТК. Проверка негативных значений при создании вакансии")
    public void negativeVerificationWhenCreateVacancy() {
        openPage(user, VacancyPage.class)
                .clickButtonCreateVacancy()
                .checkHighlightingRequiredField()
                .checkHighlightingStartingNumberField("Сохранить")
                .checkNegativeDifferenceFields(SALARY_MIN, SALARY_MAX)
                .checkNegativeDifferenceFields(EXPERIENCE_FROM, EXPERIENCE_TO);
    }

}
