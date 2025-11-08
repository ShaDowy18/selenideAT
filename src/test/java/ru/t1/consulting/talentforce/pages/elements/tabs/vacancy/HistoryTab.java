package ru.t1.consulting.talentforce.pages.elements.tabs.vacancy;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;

@Id(value = "pane-audit")
@Title(name = "История")
public class HistoryTab extends Element {

    public HistoryTab() {
        super($x("//div[@id='pane-audit']"));
    }

    @Step("Проверка записи")
    public HistoryTab checkRecord(RecordType recordType, LocalDateTime date, UserModel user, String... listValue) {
        SelenideElement record = $x(String.format(recordType.xpath, listValue)).parent().shouldBe(clickable, Duration.ofSeconds(30));
        step("Дата:" + date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")), () ->
                record.$x("./preceding::div[@class='time']").shouldHave(text(date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))).toString());
        step("Время: " + date.format(DateTimeFormatter.ofPattern("HH:mm")), () ->
                record.parent().$x(".//p[@class='message-header__time']").shouldHave(text(date.format(DateTimeFormatter.ofPattern("HH:mm")))).toString());
        step("Пользователь: " + user.getLast_name() + " " + user.getFirst_name(), () ->
                record.parent().$x(".//p[@class='message-header__author']").shouldHave(text(user.getLast_name() + " " + user.getFirst_name())));
        step("Текст: " + Arrays.toString(listValue), () -> record.$x("./p[@class='message-text']").shouldBe(visible));
        return this;
    }

    public enum RecordType {
        ATTACH_RECORD("//p[@class='message-text' and normalize-space()='К вакансии добавлен кандидат %s']", 1),
        DETACH_RECORD("//p[@class='message-text' and normalize-space()='Из вакансии удалён кандидат %s']", 1),
        CHANGE_STATUS_RECORD("//p[@class='message-text' and contains(.,'Обновлено значение поля') and contains(.,'Статус') and contains(.,'%s') and contains(.,'%s')]", 2),
        CHANGE_VALUE_RECORD("//p[@class='message-text' and contains(.,'Обновлено значение поля') and contains(.,'%s') and contains(.,'%s') and contains(.,'%s')]", 3),
        COMMENT("//p[@class='message-text' and contains(.,'Был оставлен Комментарий')]", 0),
        //Для истории согласования
        SENT_FOR_REVISION("//p[@class='message-text' and contains(.,'Отправлено на доработку')]", 0),
        REJECT("//p[@class='message-text' and contains(.,'Отклонено')]", 0),
        CANCEL("//p[@class='message-text' and contains(.,'Отменено')]", 0),
        APPROVE("//p[@class='message-text' and contains(.,'Согласовано')]", 0),
        REDIRECTED("//p[@class='message-text' and contains(.,'Перенаправлено на') and contains(.,'%s')]", 1),
        REDIRECTED_FROM_ANOTHER_USER("//p[@class='message-text' and contains(.,'Перенаправлено от') and contains(.,'%s')and contains(.,'на %s')]", 2);

        public final String xpath;
        public final int countValue;

        RecordType(String xpath, int countValue) {
            this.xpath = xpath;
            this.countValue = countValue;
        }
    }
}
