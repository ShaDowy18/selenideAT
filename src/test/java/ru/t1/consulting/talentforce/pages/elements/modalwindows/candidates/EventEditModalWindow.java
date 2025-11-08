package ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.Field;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.fields.Field.FieldType.*;
import static ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates.EventEditModalWindow.NewEventField.*;

/**
 * Класс для работы с модальным окном "Новая встреча"
 */
@Slf4j
public class EventEditModalWindow extends ModalWindow {

    public EventEditModalWindow() {
        super("Новая встреча", SearchStrategy.INNER_ELEMENT);
    }

    public EventEditModalWindow(String windowName) {
        super(windowName);
    }

    @Step("Проверить отображение кнопок \"Отмена\" и \"Сохранить\"")
    public EventEditModalWindow checkButtons(boolean expectedVisibility) {
        RegularButton.byText("Отмена", getSelf()).checkVisible(expectedVisibility);
        RegularButton.byText("Сохранить", getSelf()).checkVisible(expectedVisibility);
        return this;
    }

    @Step("Нажать 'Сохранить' встречу")
    public EventEditModalWindow clickSaveMeeting(boolean expectedSuccess) {
        RegularButton.byText("Сохранить", getSelf()).click();
        checkVisible(!expectedSuccess);
        return this;
    }

    /**
     * Ввести значение в поля назначения встречи
     */
    public EventEditModalWindow fillField(NewEventField newEventField, String... values) {
        sleep(500);
        if (newEventField.type == INPUT) new Field(newEventField.name, newEventField.type).getSelf().clear();
        new Field(newEventField.name, newEventField.type).getSelf().scrollIntoView(true).sendKeys(values);
        if (newEventField.type == INPUT)
            new Field(newEventField.name, newEventField.type).getSelf().shouldBe(visible).sendKeys(Keys.ARROW_DOWN, Keys.ENTER);
        return this;
    }

    /**
     * Выбрать значение выпадающего списка
     */
    public EventEditModalWindow selectValueOfList(String value) {
        String fieldValue = "//span[starts-with(normalize-space(text()),'%s')]/ancestor::li']";
        $(By.xpath(String.format(fieldValue, value))).shouldBe(visible).click();
        return this;
    }

    @Step("Проверить поле \"{newEventField.name}\"")
    public EventEditModalWindow checkField(NewEventField newEventField, String value) {
//        new InputField(newEventField.name).getSelf().click();
//        new InputField(newEventField.name).getSelf().click(ClickOptions.withOffset(-50, -50));
        if (newEventField.equals(TIME_TO)) {
            new InputField(TIME_TO.name).getSelf().click();
            new InputField(TIME_FROM.name).getSelf().click();
            new InputField(TIME_TO.name).checkCurrentValue(value);
        }
        new InputField(newEventField.name).checkCurrentValue(value);
        return this;
    }

    /**
     * Проверить отображение поля назначения встречи
     */
    public EventEditModalWindow checkField(NewEventField field, boolean expectedVisibility) {
        new Field(field.name, field.type).checkVisible(expectedVisibility);
        return this;
    }

    public void checkVacancyList(VacancyModel... vacancies) {
        step("Проверить выпадающий список вакансий: ", () -> {
            new Field(NewEventField.VACANCY.name, NewEventField.VACANCY.type).getSelf().click();
            SelenideElement list = $x("//div[@x-placement]").shouldBe(visible);
            Arrays.stream(vacancies).forEach(vac -> {
                String department = sql.getSQLVacancies().getDepartment(vac.getId());
                UserModel lineManager = sql.getSQLUsers().getUserById(vac.getLine_manager_id());
                step(vac.getName() + "\n" + lineManager.getLast_name() + " " + lineManager.getFirst_name() +
                        ", " + department, () ->
                        list.$x(".//li[.//*[normalize-space(.)='" + vac.getName() + "']]").shouldBe(visible)
                                .$x(".//span[@class='full-option__item__description']")
                                .shouldHave(text(lineManager.getLast_name() + " " + lineManager.getFirst_name()))
                                .shouldHave(text(", " + department)));
            });
        });
    }

    /**
     * Проверить доступность поля назначения встречи
     */
    public EventEditModalWindow checkFieldActivity(NewEventField field, boolean expectedActivity) {
        new Field(field.name, field.type).checkClickable(expectedActivity);
        return this;
    }

    @Step("Проверить валидацию поля {field.name} для ввода комментария")
    public EventEditModalWindow checkValidationField(NewEventField field) {
        new Field(field.name, field.type).getSelf().clear();
        new Field(field.name, field.type).getSelf().shouldHave(cssValue("background-color", "rgba(255, 225, 222, 1)"));
        return this;
    }

    @Step("Проверить недоступность прошедших дат для назначения встречи")
    public void checkDisablePastDate() {
        int testDate = Math.min(LocalDate.now().getDayOfMonth(), 30);
        new Field(MEETING_DATE.name, MEETING_DATE.type).getSelf().click();
        $x("//button[@aria-label='Предыдущий месяц']").click();
        $x("//td[contains(@class,'normal') and .//*[normalize-space(text())='" + testDate + "']]")
                .shouldBe(visible)
                .shouldHave(attribute("class", "normal disabled"));
    }

    /**
     * Выбрать дату со смещением от текущей
     */
    public EventEditModalWindow selectDate(int offset) {
        LocalDate date = LocalDate.now().plusDays(offset);
        int testDate = date.getDayOfMonth();
        step("Выбрать дату " + date, () -> {
            new Field(MEETING_DATE.name, MEETING_DATE.type).getSelf().click();
            $x("//td[@class='available' and .//*[normalize-space(text())='" + testDate + "']]")
                    .shouldBe(visible).click();
        });
        return this;
    }

    @Step("Проверить панель \"Участники\"")
    public EventEditModalWindow checkMembersBlock() {
        SelenideElement members = $x("//div[@class='members']");
        step("- заголовок", () -> members.$x(".//p[@class='members__title']").shouldHave(text("Участники")));
        step("- поле поиска", () -> members.$x(".//input[@placeholder='ФИО']").shouldBe(visible));
        step("- кнопка \"Добавить\"", () -> RegularButton.byText("Добавить", members)
                .checkVisible(true)
                .checkClickable(false));
        step("- планировщик с участниками", () -> members.$x(".//div[@class='planner']").shouldBe(visible));
        return this;
    }

    @Step("Проверить отображение участника")
    public EventEditModalWindow checkMember(UserModel user, boolean mailSet) {
        String role = sql.getSQLUsers().getRoleNameById(sql.getSQLUsers().getIDUserRoleByLoginUser(user.getUser_name()));
        String error = "Сотрудник не указал почту в профиле в TalentForce. " +
                "Вы можете найти участника через поиск по имени или почте.";
        SelenideElement member = $x("//div[@class='planner__member' and .//*[contains(text(), '" +
                user.getLast_name() + "')]]");
        step("- фамилия и инициал имени участника: " + user.getLast_name() + " " + user.getFirst_name().charAt(0) +
                ".", () ->
                member.$x(".//p[contains(@class,'member-name')]")
                        .shouldHave(text(user.getLast_name() + " " + user.getFirst_name().charAt(0) + ".")));
        if (role != null) {
            step("- роль участника: " + role, () ->
                    member.$x(".//p[contains(@class,'member-job')]").shouldHave(text(role)));
        }
        if (mailSet)
            step("- слоты свободного времени", () -> member.$x(".//div[@class='planner__member-time']")
                    .shouldBe(visible));
        else
            step("- заглушка отсутствия почты с текстом: " + error, () ->
                    member.$x(".//div[contains(@class,'planner__member-error')]")
                            .shouldBe(visible).shouldHave(text(error)));
        return this;
    }

    public EventEditModalWindow checkMemberPlanner(UserModel user, LocalTime timeFrom, LocalTime timeTo,
                                                   boolean expectedFilled) {
        step("Проверить, что временной слот с " + timeFrom.toString() + " до " + timeTo.toString() +
                (expectedFilled ? " занят" : " свободен"), () -> {

            SelenideElement member = $x("//div[@class='planner__member' and .//*[contains(text(), '" +
                    user.getLast_name() + "')]]");
            int countOfSlot = (int) Math.ceil((double) ChronoUnit.MINUTES.between(timeFrom, timeTo) / 30);
            for (int i = 0; i < countOfSlot; i++) {
                checkSlot(member, timeFrom.plusMinutes(i * 30L), expectedFilled);
            }
        });
        return this;
    }

    public void checkSlot(SelenideElement parent, LocalTime time, boolean expectedFilled) {
        List<String> slotHours = $$x("//p[@class='planner__head-text']")
                .asFixedIterable()
                .stream()
                .map(t -> Objects.requireNonNull(t.getAttribute("innerText")).trim())
                .toList();
        int index = slotHours.indexOf(time.withMinute(0).toString());
        parent.$$x(".//div[@class='slot' or @class='slot slot--selected']")
                .get(index)
                .$x("./div[" + (time.getMinute() >= 30 ? "2" : "1") + "]")
                .shouldHave(attributeMatching("class", expectedFilled ? ".*filled" : ".*opened"));
    }


    @Step("Проверить отображение свитчера \"{switcher.name}\"")
    public EventEditModalWindow checkSwitcher(EventSwitchers switcher) {
        $x("//div[normalize-space()='" + switcher.name + "']/div[@role='switch']")
                .shouldBe(visible, clickable);
        return this;
    }

    public EventEditModalWindow setSwitch(EventSwitchers switcher, boolean position) {
        step("Переключить свитчер \"" + switcher.name + "\"", () -> {
            SelenideElement elem = $x("//div[normalize-space()='" + switcher.name + "']/div[@role='switch']")
                    .shouldBe(clickable);
            boolean isChecked = Objects.requireNonNull(elem.getAttribute("class")).contains("is-checked");
            if (!isChecked && position) {
                elem.click();
                step("- развернут блок отправки письма", () ->
                        $(By.id("email_form")).shouldBe(Condition.visible));
            }
            if (isChecked && !position) {
                elem.click();
                $(By.id("email_form")).shouldNotBe(Condition.visible);
            }
        });
        return this;
    }

    @Step("Проверить отображение placeholder в поле {newEventField.name})")
    public EventEditModalWindow checkPlaceholder(NewEventField newEventField, String expectedPlaceholder) {
        Field fieldElement = new Field(newEventField.name, newEventField.type);
        fieldElement.getSelf().shouldHave(Condition.attribute("placeholder"));
        if (expectedPlaceholder != null) {
            fieldElement.getSelf().shouldHave(Condition.attribute("placeholder", expectedPlaceholder));
        }
        return this;
    }

    @Getter
    public enum NewEventField {

        MEETING_THEME("Тема", INPUT),
        MEETING_POINT("Место встречи", INPUT),
        VACANCY("Вакансия", DROPDOWN_SINGLE),
        CANDIDATE("Кандидат", DROPDOWN_SINGLE),
        DESCRIPTION("Описание", TEXT_AREA_BY_PLACEHOLDER),
        CALENDAR("Календарь", DROPDOWN_SINGLE),
        MEETING_DATE("Дата", DATE),
        TIME_FROM("Время с", INPUT),
        TIME_TO("до", INPUT),
        PARTICIPANTS("Участники", INPUT),
        RESUME_TEMPLATE("Выбранный шаблон резюме будет добавлен во встречу как вложение", DROPDOWN_SINGLE),
        EMAIL_TEMPLATE("Шаблон письма", DROPDOWN_SINGLE);

        public final String name;
        private final Field.FieldType type;

        NewEventField(String name, Field.FieldType type) {
            this.name = name;
            this.type = type;
        }
    }

    @Getter
    public enum EventSwitchers {
        ATTACH_DOCUMENT("Вложить документ или резюме"),
        SENT_EMAIL("Отправить Email после создания встречи");

        public final String name;

        EventSwitchers(String name) {
            this.name = name;
        }
    }

}
