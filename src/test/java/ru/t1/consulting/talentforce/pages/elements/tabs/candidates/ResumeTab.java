package ru.t1.consulting.talentforce.pages.elements.tabs.candidates;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.FullTextOfResumeModalWindow;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;

public class ResumeTab extends Element {

    public ResumeTab() {
        super($x("//div[@id='pane-resumes_list']"));
    }

    @Step("Проверить отсутствие Резюме")
    public void checkNoResume() {
        getSelf().$x(".//div[@class='resume-list']").shouldBe(visible)
                .shouldHave(text("Резюме еще не были добавлены. Вы можете добавить их с помощью кнопки «Редактировать»"));
    }

    public ResumeTab checkResumeTabs(String... resumeName) {
        checkResumeTabs(List.of(resumeName));
        return this;
    }

    @Step("Проверить, что вкладки резюме: {resumeName}")
    public ResumeTab checkResumeTabs(List<String> resumeNames) {
        getSelf().$$x(".//div[@role='tab']").shouldHave(CollectionCondition.textsInAnyOrder(resumeNames));
        return this;
    }

    public ResumeTab checkResumeTab(String resumeSource) {
        step("Проверить, что открыто резюме " + resumeSource, () ->
                getSelf().$x(".//div[@role='tab' and @aria-selected='true']").shouldHave(text(resumeSource)));
        return this;
    }

    @Step("Переключиться на самое старое резюме (самая правая вкладка резюме)")
    public ResumeTab switchToOldestResume() {
        ElementsCollection listTabs = getSelf().$$x(".//div[@role='tab']");
        SelenideElement oldestResume = listTabs.get(listTabs.size() - 1);
        oldestResume.hover().click();
        return this;
    }

    public ResumeTab switchToResume(String resumeSource) {
        step("Переключиться на  резюме " + resumeSource, () ->
                getSelf().$x(".//div[@role='tab' and .//*[normalize-space(text())='" + resumeSource + "']]").click());
        return this;
    }

    public ResumeTab checkDesiredPosition(CandidateModel candidate) {
        checkDesiredPosition(candidate.getSpecialty());
        return this;
    }

    @Step("Проверить отображение \"Желаемая должность\"")
    public ResumeTab checkDesiredPosition(String position) {
        getSelf().$x(".//div[@class='item specialty']").shouldBe(visible)
                .shouldHave(text(position));
        return this;
    }

    @Step("Проверить отображение \"Желаемой зарплаты\"")
    public ResumeTab checkDesiredSalary(CandidateModel candidate) {
        SelenideElement salary = getSelf().$x(".//div[@class='item salary_group']");
        if (candidate.getSalary() != null) {
            salary.shouldBe(visible).shouldHave(text(BasePage.convertSalary(candidate.getSalary())));
        } else System.out.println("У кандидата не указана желаемая зарплата");
        WebElementCondition condition = Condition.text(candidate.getIncome_type());
        switch (candidate.getIncome_type()) {
            case "gross", "net" -> salary.should(condition);
            default -> salary.should(not(condition));
        }
        return this;
    }

    @Step("Проверить отображение \"Желаемой зарплаты\"")
    public ResumeTab checkDesiredSalary(String salary) {
        getSelf().$x(".//div[@class='item salary_group']").shouldBe(visible).shouldHave(text(salary));
        return this;
    }

    @Step("Проверить отсутствие отображения \"Желаемой зарплаты\"")
    public ResumeTab checkAbsenceOfSalary() {
        getSelf().$x(".//div[@class='item salary_group']").shouldBe(empty);
        return this;
    }

    @Step("Проверить скрытие отображения \"Желаемой зарплаты\"")
    public ResumeTab checkHidingOfSalary() {
        getSelf().$x(".//div[@class='item salary_group']").shouldNotBe(visible);
        return this;
    }

    @Step("Проверить отсутствие отображения типа ЗП")
    public ResumeTab checkAbsenceOfSalaryType() {
        getSelf().$x(".//div[@class='item salary_group']").shouldNotHave(text("gross")).shouldNotHave(text("net"));
        return this;
    }

    @Step("Проверить отображение кнопки \"Открыть полный текст\"")
    public ResumeTab checkFullResumeTextButton(boolean expectedVisibility) {
        RegularButton.byText("Открыть полный текст").checkVisible(expectedVisibility);
        return this;
    }

    @Step("Нажать на кнопку \"Открыть полный текст\"")
    public FullTextOfResumeModalWindow clickViewFullTextResume() {
        RegularButton.byText("Открыть полный текст").click();
        new FullTextOfResumeModalWindow()
                .checkVisible(true);
        return new FullTextOfResumeModalWindow();
    }

    @Step("Проверить что значение поля {resumeValues.valueName} - {value}")
    public ResumeTab checkField(ResumeValues resumeValues, String value) {
        getSelf().$x(".//div[normalize-space(text())='" + resumeValues.valueName + "']/following::*[1]")
                .scrollIntoView("{block: \"center\"}")
                .shouldBe(visible).shouldHave(text(value));
        return this;
    }

    @Step("Проверить ссылку в поле \"Ссылка на источник резюме\"")
    public void checkSourceResumeLink(String resumeLink) {
        $x("//a[@class='hyperlink']").shouldHave(attribute("href", resumeLink));
    }

    @Step("Проверить отсутствие ссылки на резюме")
    public void checkAbsenceOfResumeLink() {
        $x("//a[@class='hyperlink']").shouldNotBe(visible);
    }

    @Step("Проверить раздел \"Опыт работы\"")
    public ResumeTab checkExperience(CandidateModel candidate) {
        SelenideElement panelExperience = $x("//div[@class='panel--detail']");
        panelExperience.$x("./div[@class='panel__title']").shouldBe(visible).shouldHave(text("Опыт работы (лет) " + candidate.getExperience()));
        panelExperience.$x(".//div[@class='detail__column--left']").shouldBe(visible)
                .shouldHave(text(LocalDate.now().minusDays(1000).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))))
                .shouldHave(text(LocalDate.now().minusDays(500).format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))))
                .shouldHave(text("1 год"));
        panelExperience.$x(".//div[@class='detail__column--right']").shouldBe(visible)
                .shouldHave(text("TalentForce"))
                .shouldHave(text("Специалист по автотестированию"))
                .shouldHave(text("Автотестил как мог"));
        return this;
    }

    @Step("Проверить раздел \"Ключевые навыки\"")
    public ResumeTab checkKeySkills(List<String> skills) {
        $$x("//div[@class='panel--skills']//span[contains(@class,'el-tag')]")
                .shouldHave(CollectionCondition.textsInAnyOrder(skills));
        return this;
    }

    @Step("Проверить присутствие навыка {skill} в разделе \"Ключевые навыки\"")
    public void checkKeySkill(String skill) {
        $$x("//div[@class='panel--skills']//span[contains(@class,'el-tag')]")
                .find(Condition.text(skill)).shouldBe(visible);
    }

    @Step("Проверить раздел \"Обо мне\"")
    public ResumeTab checkAboutMe(String aboutMe) {
        SelenideElement panelAbout = $x("//div[@class='panel--about']");
        panelAbout.$x("./div[@class='panel__title']").shouldBe(visible).shouldHave(text("Обо мне"));
        panelAbout.$x("./div[@class='panel__text']").shouldBe(visible).shouldHave(text(aboutMe));
        return this;
    }

    public ResumeTab checkAboutMe(CandidateModel candidate) {
        checkAboutMe(candidate.getAbout_oneself());
        return this;
    }

    @Step("Проверить раздел \"Образование\"")
    public ResumeTab checkEducation() {
        SelenideElement panelEducation = $x("//div[@class='panel--education']");
        panelEducation.$x("./div[@class='panel__title']").shouldBe(visible).shouldHave(text("Образование"));
        panelEducation.$x(".//div[@class='detail__column--left']").shouldBe(visible)
                .shouldHave(text("Доктор наук"))
                .shouldHave(text("2018"));
        panelEducation.$x(".//div[@class='detail__column--right']").shouldBe(visible)
                .shouldHave(text("НИУ МЭИ"))
                .shouldHave(text("Тестировщик от 0 до PRO"));
        return this;
    }

    @Step("Проверить раздел \"Повышение квалификации\"")
    public ResumeTab checkTraining() {
        SelenideElement panelTraining = $x("//div[@class='panel--training']");
        panelTraining.$x("./div[@class='panel__title']").shouldBe(visible).shouldHave(text("Повышение квалификации"));
        panelTraining.$x(".//div[@class='detail__column--left']").shouldBe(visible)
                .shouldHave(text("2020"));
        panelTraining.$x(".//div[@class='detail__column--right']").shouldBe(visible)
                .shouldHave(text("GeekBrains"))
                .shouldHave(text("QA Automation"));
        return this;
    }

    @Step("Проверить раздел \"Знание языков\"")
    public void checkLanguages() {
        SelenideElement panelLanguages = $x("//div[@class='panel--languages']");
        panelLanguages.$x("./div[@class='panel__title']").shouldBe(visible).shouldHave(text("Знание языков"));
        panelLanguages.$x("./div[@class='panel__languages']").shouldBe(visible).shouldHave(text("Йоруба — B2"));
    }

    public enum ResumeValues {
        ADDED("Добавил"),
        UPDATE_DATE("Дата обновления"),
        RESUME_SOURCE("Источник резюме"),
        RESUME_LINK("Ссылка на резюме");

        private final String valueName;

        ResumeValues(String valueName) {
            this.valueName = valueName;
        }
    }

    public static class DetailExperience extends Element {
        public DetailExperience(int number) {
            super($$x("//div[@class='detail__column']").get(number));
        }

        @Step("Проверить период работы")
        public DetailExperience checkPeriod(String... period) {
            for (String date : period) {
                getSelf().$x(".//div[@class='experience__date']").shouldHave(text(date));
            }
            return this;
        }

        @Step("Проверить продолжительность работы")
        public DetailExperience checkDuration(String duration) {
            getSelf().$x(".//div[@class='experience__length']").shouldHave(text(duration));
            return this;
        }

        @Step("Проверить описание опыта работы ")
        public void checkTextExperience(String text) {
            getSelf().$x(".//div[@class='experience__post-desc']").shouldHave(text(text));
        }
    }
}
