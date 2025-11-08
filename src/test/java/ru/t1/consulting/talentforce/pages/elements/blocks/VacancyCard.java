package ru.t1.consulting.talentforce.pages.elements.blocks;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyPage;

import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;


public class VacancyCard extends Element {
    public VacancyCard(SelenideElement self) {
        super(self);
    }

    public VacancyCard(String vacancyId) {
        super($x("//div[@class='vacancy' and .//a[contains(@href, '" + vacancyId + "')]]"));
    }

    public VacancyCard(int number) {
        super($x("//div[@class='vacancy'][" + number + "]"));
    }

    public VacancyCard checkVacancyName(String value) {
        step("Проверить, что наименование вакансии - " + value, () -> {
            getSelf().$x(".//h3[@class='header__title-text primary']")
                    .shouldHave(Condition.exactText(value));
        });
        return this;
    }

    public VacancyCard checkCheckboxSelectCard() {
        step("Проверить, что отображается чекбокс выделения вакансии", () -> {
            getSelf().$x(".//label/span[contains(@class,'el-checkbox__input')]").shouldBe(Condition.visible);
        });
        return this;
    }

    public VacancyPage selectVacancy() {
        step("Выбрать вакансию", () ->
                getSelf().$x(".//label/span[contains(@class,'el-checkbox__input')]").click()
        );
        return new VacancyPage();
    }

    public VacancyCard checkCustomName(String customName) {
        step("Проверить, что пользовательское наименование вакансии - " + customName, () -> {
            getSelf().$x(".//span[@class='header__title-description']")
                    .shouldHave(Condition.exactText(customName));
        });
        return this;
    }

    public VacancyCard enterCustomName(String customName) {
        step("Ввести пользовательское наименование вакансии - " + customName, () -> {
            SelenideElement customNameField = getSelf().$x(".//span[@class='header__title-description']");
            customNameField.clear();
            customNameField.sendKeys(customName);
        });
        return this;
    }

    public VacancyCard checkVacancyStatus(String vacancyStatus) {
        step("Проверить, что статус вакансии - " + vacancyStatus, () -> {
            getSelf().$x(".//span[contains(@class,'status-tag')]")
                    .shouldHave(Condition.exactText(vacancyStatus));
        });
        return this;
    }

    public VacancyCard checkVacancyReasonForOpening(String reasonForOpening) {
        step("Проверить, что причина открытия вакансии - " + reasonForOpening, () -> {
            getSelf().$x(".//span[contains(@class,'reason-tag')]")
                    .shouldHave(Condition.exactText(reasonForOpening));
        });
        return this;
    }

    public VacancyCard checkVacancySkills(String vacancyKeySkill) {
        step("Проверить, что ключевые навыки вакансии - " + vacancyKeySkill, () -> {
            getSelf().$x(".//span[contains(@class,'skills-tag')]")
                    .shouldHave(Condition.exactText(vacancyKeySkill));
        });
        return this;
    }

    public VacancyCard checkVacancyLocation(String vacancyLocation) {
        step("Проверить, что локация вакансии - " + vacancyLocation, () -> {
            getSelf().$x(".//p[contains(.,'Локация')][1]/following::p[1]")
                    .shouldHave(Condition.exactText(vacancyLocation));
        });
        return this;
    }

    public VacancyCard checkVacancyOpenPositions(int openPosition) {
        step("Проверить, что количество открытых позиций - " + openPosition, () -> {
            getSelf().$x(".//p[contains(.,'Количество')][1]/following::p[1]")
                    .shouldHave(Condition.exactText(openPosition + " чел."));
        });
        return this;
    }

    public VacancyCard checkVacancyGrade(String grade) {
        step("Проверить, что грейд вакансии - " + grade, () -> {
            getSelf().$x(".//p[contains(.,'Грейд')][1]/following::p[1]")
                    .shouldHave(Condition.exactText(grade));
        });
        return this;
    }

    public VacancyCard checkVacancyProjectDirector(UserModel projectDirector) {
        step("Проверить, что Директор проекта вакансии - " + projectDirector, () -> {
            getSelf().$x(".//p[contains(.,'Директор проекта')][1]/following::p[1]")
                    .shouldHave(Condition.text(projectDirector.getFirst_name())).shouldHave(Condition.text(projectDirector.getLast_name()));
        });
        return this;
    }

    public VacancyCard checkVacancyBusinessUnit(String businessUnit) {
        step("Проверить, что Бизнес Юнит вакансии - " + businessUnit, () -> {
            getSelf().$x(".//p[contains(.,'Бизнес Юнит')][1]/following::p[1]")
                    .shouldHave(Condition.exactText(businessUnit));
        });
        return this;
    }

    public VacancyCard checkVacancyProject(String project) {
        step("Проверить, что Проект вакансии - " + project, () -> {
            getSelf().$x(".//p[contains(.,'Проект')][1]/following::p[1]")
                    .shouldHave(Condition.exactText(project));
        });
        return this;
    }

    public VacancyCard checkVacancyProgressBar() {
        step("Проверить, что отображается progress-bar закрытия вакансии", () -> {
            getSelf().$x(".//div[@class='el-progress-bar__outer']")
                    .shouldBe(Condition.visible);
        });
        return this;
    }

}
