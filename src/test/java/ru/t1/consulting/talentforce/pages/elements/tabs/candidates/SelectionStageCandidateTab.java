package ru.t1.consulting.talentforce.pages.elements.tabs.candidates;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import lombok.Getter;
import lombok.SneakyThrows;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SettingUpStageModalWindow.ResponsibleUser;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage;
import ru.t1.consulting.talentforce.utils.SlaUtil;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.*;
import static ru.t1.consulting.talentforce.utils.SlaUtil.calculateTimeNew;

/**
 * Общий класс для работы с сайдбаром "Этапы подбора" кандидата
 */
public class SelectionStageCandidateTab extends Element {

    private static final String vacancyCard = "//div[@class='vacancy' and .//*[normalize-space(text())='%s']]";

    public SelectionStageCandidateTab() {
        super($(".rightpanel-vacancies"));
    }

    public void checkTimeOnStage(VacancyModel vacancy, int days) {
        step("Проверить отображение записи \"Осталось " + days + " дн.\" на вакансии \"" + vacancy.getName() + "\"", () ->
                $x(String.format(vacancyCard, vacancy.getName())).$x(".//div[@class='step-sla step-sla--grey']")
                        .shouldHave(text("Осталось " + days + "дн"))
        );
    }

    @Step("Проверить панель с заглушкой-текстом \"Доступ к списку вакансий ограничен настройками вашей роли\"")
    public void checkNoAccessToVacancyList() {
        $x("//div[@class='empty alert alert--info']").shouldBe(visible)
                .shouldHave(text("Доступ к списку вакансий ограничен настройками вашей роли"));
    }

    @Step("Проверить панель с заглушкой-текстом \"Нет прикрепленных вакансий\"")
    public void checkAbsenceOfVacancy() {
        $x("//div[@class='empty alert alert--info']").shouldBe(visible).shouldHave(text("Нет прикрепленных вакансий"));
    }

    @Step("Проверить список вакансий, к которым прикреплен кандидат")
    public SelectionStageCandidateTab checkListVacancy(String... vacancyName) {
        $$(".vacancy-title").shouldHave(CollectionCondition.textsInAnyOrder(vacancyName));
        return this;
    }

    @Step("Проверить лейбл вакансий (текущий этап)")
    public SelectionStageCandidateTab checkVacancyStage(VacancyModel vacancy, SelectionStage stage) {
        $x(String.format(vacancyCard, vacancy.getName())).$(By.className("stage-info__name")).shouldBe(visible).shouldHave(text(stage.getName()));
        return this;
    }

    @Step("Проверить отображение элементов карточки вакансии в списке вакансий")
    public SelectionStageCandidateTab checkVacancy(CandidateModel candidate, VacancyModel vacancy, SelectionStage stage) {
        UserModel user = sql.getSQLUsers()
                .getUserById(sql.getSQLSelectionStage().getUserTransferred(candidate, vacancy));
        SelenideElement vac = $x(String.format(vacancyCard, vacancy.getName()));
        vac.$x(".//p[contains(@class, 'vacancy__name')]").shouldBe(visible).shouldHave(text(vacancy.getName()));
        vac.$(By.className("vacancy__custom-name")).shouldBe(visible).shouldHave(text(vacancy.getHrpac_vacancy_user_name()));
        vac.$(By.className("stage-info")).shouldHave(text(stage.getName()));
//        vac.$(By.className("stage-info__position")).shouldBe(visible).shouldHave(text("0/" + vacancy.getAmount()));
        vac.$(By.className("recruiter-info")).shouldBe(visible).shouldHave(text(user.getLast_name() + " " + user.getFirst_name()));
//        vac.$(By.className("vacancy__time-work")).shouldBe(visible).shouldHave(text("В работе 0"));
        return this;
    }

    @Step("Проверить, что карточка вакансии подсвечивается голубым цветом при наведении")
    public SelectionStageCandidateTab checkHoverVacancy(String vacancyName) {
        assertThat($x(String.format(vacancyCard, vacancyName)).hover().getCssValue("background")).contains("rgb(214, 236, 255)");
        return this;
    }

    @Step("Открыть список этапов на вакансии \"{vacancy.name}\"")
    public StageBlock openStagesOnVacancy(VacancyModel vacancy) {
        sleep(500);
        $x(String.format(vacancyCard, vacancy.getName()))
                .$(".vacancy-title")
                .shouldBe(enabled, Duration.ofSeconds(30))
                .click();
        return new StageBlock();
    }

    @Step("Клик по иконке открытия карточки вакансии в новой вкладке (Открыть карточку вакансии)")
    public VacancyViewPage goToVacancy(VacancyModel vacancy) {
        $x(String.format(vacancyCard, vacancy.getName())).$(By.className("vacancy-title__icon")).click();
        Selenide.switchTo().window(1);
        getSelf().shouldNotBe(visible);
        return page(VacancyViewPage.class);
    }

    @Step("Закрыть панель подбора")
    public CandidateViewPage closeSelectionStagePanel() {
        RegularButton.byText("Этапы подбора").click();
        getSelf().shouldNotBe(visible);
        return page(CandidateViewPage.class);
    }

    /**
     * Класс для работы со списком этапов подбора
     */
    public static class StageBlock extends Element {

        By stageNameLocator = By.xpath(".//p[@class='step__name']");
        By stageDateLocator = By.xpath(".//p[@class='step__date']");
        By stageStatus = By.xpath(".//div[@class='step-status']/input");
        By currentStageLocator = By.xpath(".//div[contains(@class,'step current-step')]");

        public StageBlock() {
            super($x("//div[@class='steps']"));
        }

        public void getCandidatesDetailViewPage() {
            new CandidateViewPage();
        }

        @Step("Проверить, шапку панели \"Этапы подбора\"")
        public StageBlock checkHeaderStageBlock(int closePositions, int openPositionCount) {
            $x("//div[@class='header__secondary']").shouldBe(visible).shouldHave(text(closePositions + "/" + openPositionCount));
            return this;
        }

        @Step("Проверить, что отображаются Названия этапов согласно шаблону этапов подбора")
        public StageBlock checkStageNames(VacancyModel vacancy) {
            List<String> stages = sql.getSQLVacancies().getListOfStageNameOfTemplate(vacancy.getHrpac_vacancy_user_name());
//            String offer = sql.getSQLVacancies().getNameOfOfferStage();
            $$x("//p[@class='step__name']").shouldHave(CollectionCondition.containExactTextsCaseSensitive(stages));
            return this;
        }

        private SelenideElement getStage(SelectionStage stage) {
            return $x(String.format("//div[@class='steps']/div[contains(@class,'step') and .//p[contains(., '%s')]]", stage.getName()));
        }

        @Step("Проверить текущий этап")
        public StageBlock checkCurrentStage(SelectionStage stage) {
            sleep(1000);
            getSelf().$(currentStageLocator).$(stageNameLocator).shouldHave(text(stage.getName()), Duration.ofSeconds(20));
            return this;
        }

        @Step("Проверить отметку о прохождении этапа - {expectedDone}")
        public StageBlock checkDoneStage(SelectionStage stage, boolean expectedDone) {
            WebElementCondition condition = Condition.attribute("class", "step-passed");
            getStage(stage).$x(".//img").shouldHave(expectedDone ? condition : not(condition));
            return this;
        }

        @Step("Проверить, что дата перехода на этап: {date}")
        public void checkDateStage(SelectionStage stage, LocalDate stageDate) {
            getStage(stage).$(stageDateLocator).shouldHave(text(stageDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))));
        }

        @Step("Проверить отсутствие даты у этапа {stage.name} (отображается текст \"Не назначено\")")
        public StageBlock checkDateStage(SelectionStage stage) {
            getStage(stage).$(stageDateLocator).shouldHave(text("Не назначено"));
            return this;
        }

        @Step("Проверить текущий этап = \"{stage.name}\"")
        public StageBlock checkCurrentStage(SelectionStage stage, LocalDate stageDate) {
            checkCurrentStage(stage);
            checkDoneStage(stage, true);
            checkDateStage(stage, stageDate);
            return this;
        }

        @Step("Кликнуть по этапу \"{stage.name}\"")
        public StageBlock clickOnStage(SelectionStage stage) {
            getSelf().$x(".//div[./p[contains(text(),'" + stage.getName() + "')]]")
                    .shouldBe(Condition.enabled, Duration.ofSeconds(20))
                    .click();
            return this;
        }

        private ModalWindow goToStep(SelectionStage stage) {
            clickOnStage(stage);
            return new ModalWindow(stage.getModalWindow());
        }

        @SneakyThrows
        public <T> T goToStep(SelectionStage stage, Class<T> expectedModalWindow) {
            clickOnStage(stage);
            return expectedModalWindow.getConstructor().newInstance();
        }

        @SneakyThrows
        @Step("Перевести кандидата на этап \"{stage.name}\"")
        public <F> F goToStage(SelectionStage stage, Class<F> nameClass) {
            switch (stage) {
                case PHONE_INTERVIEW -> {
                    ModalWindow window = goToStep(stage);
                    if (new InputField("Тема").getSelf().is(visible, Duration.ofSeconds(5))) {
                        new InputField("Тема").input("AT " + PHONE_INTERVIEW.getName());
                    }
                    window.clickButton("Перевести");
                    return page(nameClass);
                }
                case OFFER -> {
                    goToStep(OFFER);
                    return nameClass.getConstructor(String.class).newInstance(OFFER.getModalWindow());
                }
                case EXIT_PREPARATION -> {
                    goToStep(EXIT_PREPARATION);
                    return nameClass.getConstructor(String.class).newInstance(EXIT_PREPARATION.getModalWindow());
                }
                case REJECTION -> {
                    goToStep(REJECTION);
                    return nameClass.getConstructor().newInstance();
                }
                case SECURITY_SERVICE -> {
                    goToStep(SECURITY_SERVICE).clickButton("Перевести");
                    return page(nameClass);
                }
                default -> {
                    goToStep(stage).clickOk();
                    return page(nameClass);
                }
            }
        }

        public StageBlock checkStageIsClickable(SelectionStage stage, boolean shouldBeClickable) {
            step("Проверить, что этап '" + stage.getName() + "' " + (shouldBeClickable ? "" : "не") + "кликабелен", () -> {
                getSelf().$x(".//div/p[text()='" + stage.getName() + "']/..").shouldHave(Condition.attribute("class", "checked-box no-focus"));
            });
            return this;
        }

        public CandidateQuestionnaireDetailViewPage goToSecurityQuestionnaire() {
            getSelf().$x(".//a[normalize-space(.)='Анкета СБ']").click();
            switchTo().window(1);
            switchTo().frame("iframe");
            return new CandidateQuestionnaireDetailViewPage();
        }

        /**
         * Получить наименование ссылки на этапе
         */
        private String getLinkAtStage(SelectionStage stage) {
            return switch (stage) {
                case SECURITY_SERVICE -> "Анкета СБ";
                case OFFER -> "Оффер";
                case EXIT_PREPARATION -> "Заявка на выход";
                default -> throw new IllegalStateException("На этапе \"" + stage.getName() + "\" нет ссылки");
            };
        }

        public StageBlock checkLinkAtStage(SelectionStage stage, boolean expectedVisibility) {
            String linkName = getLinkAtStage(stage);
            step("Проверить видимость ссылки на " + linkName + " на этапе \"" + stage.getName() + "\"", () ->
                    getStage(stage).$x(".//a[normalize-space()='" + linkName + "']").shouldBe(expectedVisibility ? visible : not(visible))
            );
            return this;
        }

        @Step("Нажать на ссылку на этапе подбора \"{stage}\"")
        public void clickLinkAtStage(SelectionStage stage) {
            getStage(stage).$x(".//a").shouldBe(visible, enabled).click();
        }

        public StageBlock checkDetachFromVacancyButton(boolean expectedActivity) {
            RegularButton.byText("Открепить от вакансии").checkClickable(expectedActivity);
            return this;
        }

        public ModalWindow clickDetachFromVacancy(VacancyModel vacancy) {
            RegularButton.byText("Открепить от вакансии").click();
            $x("//div[@class='el-dialog']").shouldBe(visible, enabled);
            ModalWindow detach = new ModalWindow("Открепить от вакансии", ModalWindow.SearchStrategy.ROOT_ELEMENT);
            detach.getSelf().$x(".//span[@class='stringText']")
                    .shouldHave(text("Вы действительно хотите удалить связь с вакансией " + vacancy.getName() + "?"));
            return detach;
        }

        public SelectionStageCandidateTab closeStageBlock() {
            RegularButton.byText("Этапы подбора", $x("//div[@class='vacancies-tab']")).click();
            return page(SelectionStageCandidateTab.class);
        }

        /**
         * Проверить отображение(скрытие) времени на этапе
         *
         * @param stage           - этап, на котором проводится проверка
         * @param slaDays         - установленное время на этапе (в днях)
         * @param expectedVisible - ожидаемая видимость элемента
         */
        public StageBlock checkTimeOnStage(SelectionStage stage, int slaDays, boolean expectedVisible) {
            String visibility = expectedVisible ? "отображена" : "скрыта";
            step(visibility + " запись \"Осталось " + slaDays + " дн.\" на этапе \"" + stage.getName() + "\"", () ->
                    getStage(stage).$x(".//div[@class='step-sla step-sla--grey']")
                            .should(expectedVisible ? text("Осталось " + slaDays + "дн") : not(visible))
            );
            return this;
        }

        /**
         * Проверить отображение(скрытие времени на этапе
         *
         * @param stage           - этап, на котором проводится проверка
         * @param slaTime         - установленное время на этапе (в секундах)
         * @param timeSpent       - время, проведенное кандидатом на этапе (в секундах)
         * @param expectedVisible - ожидаемая видимость элемента
         */
        public void checkTimeOnStage(SelectionStage stage, int slaTime, int timeSpent, boolean expectedVisible) {
            sleep(1000);
            String visibility = expectedVisible ? "отображена" : "скрыта";
            SlaUtil slaStatus = calculateTimeNew(slaTime, timeSpent);
            WebElementCondition conditionVisible = Condition.and("Статус SLA", visible, text(slaStatus.getText()),
                    Condition.cssValue("background-color", slaStatus.getColorRgb()));
            step(visibility + " запись " + slaStatus.getText() + " на этапе \"" + stage.getName() + "\"", () -> {
                getStage(stage).$x(".//div[@class='step-sla step-sla--" + slaStatus.getColorName() + "']")
                        .shouldBe(expectedVisible ? conditionVisible : not(visible));
            });
        }

        /**
         * Проверить отображение иконки об ошибке (если на вакансии не установлен участник = ответственному на этапе)
         *
         * @param stage           - этап для проверки
         * @param user            - ответственный для этапа
         * @param expectedVisible - ожидаемая видимость иконки
         *                        (если true, то также проверяется всплывающая подсказка при наведении на иконку)
         */
        public void checkAttentionOfAbsenceResponsible(SelectionStage stage, ResponsibleUser user, boolean expectedVisible) {
            String visibility = expectedVisible ? "отображение" : "скрытие";
            SelenideElement attentionIcon = getStage(stage).$x(".//*[local-name()='svg' and @class='el-tooltip']");
            step("Проверить " + visibility + " иконки ошибки при отсутствии ответственного на этапе \"" + stage.getName() + "\"", () -> {
                attentionIcon.shouldBe(expectedVisible ? visible : not(visible));
                if (expectedVisible) {
                    step("при наведении курсора на иконку отображается всплывающее сообщение \"В вакансии не выбран ответственный " + user.getName() + "\"", () -> {
                        attentionIcon.hover();
                        $x("//div[@role='tooltip' and @x-placement]")
                                .shouldHave(text("В вакансии не выбран ответственный " + user.getName()));
                    });
                }
            });
        }

        /**
         * Проверить текущий статус на этапе
         */
        @Step("Проверить текущий статус на этапе \"stage.name\"")
        public StageBlock checkCurrentStatus(SelectionStage stage, String status) {
            new DropDownListField(getStage(stage), "Статус")
                    .checkCurrentValue(status.equals("Не выбран") ? "" : status)
                    .checkPlaceholder("Не выбран");
            return this;
        }

        @Step("Проверить текущий статус на этапе \"stage.name\"")
        public StageBlock checkStatusOnPreviousStage(SelectionStage stage, String status) {
            getStage(stage)
                    .$x(".//p[normalize-space(text())='Статус']/following-sibling::div")
                    .shouldHave(text(status.equals("Не выбран") ? "" : status));
            return this;
        }

        /**
         * Проверить видимость статуса на этапе
         */
        public void checkStatusVisible(SelectionStage stage, boolean expectedVisible) {
            step("Проверить отображение статуса на этапе \"" + stage.getName() + "\"", () ->
                    new DropDownListField(getStage(stage), "Статус").checkVisible(expectedVisible)
            );
        }

        /**
         * Проверить доступные статусы на этапе
         */
        @Step("Проверить доступные статусы на этапе \"{stage.name}\"")
        public StageBlock checkAvailableStatuses(SelectionStage stage, List<String> values) {
            new DropDownListField(getStage(stage), "Статус").checkValues(values);
            return this;
        }

        /**
         * Выбрать статус на этапе
         */
        @Step("Выбрать статус {status} на этапе {stage.name}")
        public StageBlock selectStatus(SelectionStage stage, String status) {
            new DropDownListField(getStage(stage), "Статус").select(status);
            return this;
        }

        @Getter
        public enum StageSLAStatus {
            DAYS_LEFT("grey", "Осталось %sдн", "rgba(218, 223, 228, 1)"),
            LAST_DAY("yellow", "(1/1)", "rgba(255, 211, 56, 1)"),
            EXPIRED("red", "Просрочен (%s/%s)", "rgba(252, 49, 30, 1)");

            private final String colorName;
            private final String text;
            private final String colorRGB;

            StageSLAStatus(String colorName, String text, String colorRGB) {
                this.colorName = colorName;
                this.text = text;
                this.colorRGB = colorRGB;
            }

        }
    }
}
