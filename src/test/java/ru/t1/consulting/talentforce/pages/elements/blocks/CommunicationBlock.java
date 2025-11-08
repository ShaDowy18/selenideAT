package ru.t1.consulting.talentforce.pages.elements.blocks;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.elements.Element;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import static com.codeborne.selenide.Selenide.$x;


/**
 * Клас для работы со складкой "Коммуникации"
 */
public class CommunicationBlock extends Element {

    public CommunicationBlock() {
        super($x("//div[@class='communication-tab']"));
    }

    private ElementsCollection getMessages() {
        return getSelf().$$x(".//div[@class='message-item__right']").should(CollectionCondition.sizeGreaterThan(0));
    }

    public MessageItem getMessageItem(final String messageText) {
        return new MessageItem(messageText);
    }

    public MessageItem getMessageItem() {
        return new MessageItem();
    }


    /**
     * Подкласс для работы с блоком сообщения
     */
    public class MessageItem extends Element {

        /**
         * Получить последнее сообщение с текстом; expected {textMessage}
         */
        public MessageItem(final String textMessage) {
            super(getMessages()
                    .asFixedIterable()
                    .stream()
                    .filter(elem -> Objects.requireNonNull(elem.$x(".//div[contains(@class,'message-item__description')]").getText()).equals(textMessage))
                    .findFirst()
                    .orElseThrow(IllegalStateException::new));
        }

        /**
         * Получить последнее сообщение
         */
        public MessageItem() {
            super(getMessages()
                    .asFixedIterable()
                    .stream()
                    .reduce((first, second) -> second)
                    .orElseThrow(IllegalStateException::new));
        }


        @Step("Проверка даты сообщения")
        public MessageItem checkDate(LocalDateTime dateExpected) {
            getSelf().$x(".//p[@class='secondary']")
                    .shouldHave(Condition.matchText(dateExpected.truncatedTo(ChronoUnit.MINUTES)
                            .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:"))), Duration.ZERO);
            return this;
        }

        @Step("Проверка автора сообщения")
        public MessageItem checkAuthor(final String nameAuthor) {
            getSelf().$x(".//p[@class='primary fw-500']").shouldHave(Condition.matchText(nameAuthor), Duration.ZERO);
            return this;
        }

        @Step("Проверка текста сообщения")
        public MessageItem checkText(final String text) {
            getSelf().$x(".//div[@class='message-item__description primary message-item__description--short']").shouldHave(Condition.matchText(text), Duration.ZERO);
            return this;
        }

        @Step("Проверка источника сообщения")
        public MessageItem checkSendFrom(final String from) {
            getSelf().$x(".//div[@class='message-item__info']/p").shouldHave(Condition.text("Отправлено через " + from), Duration.ZERO);
            return this;
        }

        @Step("Проверка E-mail отправителя")
        public MessageItem checkEmailSender(final String email) {
            getSelf().$x(".//span[@class='el-tag el-tag--middle el-tag--light'][1]").shouldHave(Condition.matchText(email), Duration.ZERO);
            return this;
        }

        @Step("Проверка E-mail получателя")
        public MessageItem checkEmailRecipient(final String email) {
            getSelf().$x(".//div[@class='message-item__addressees']").shouldHave(Condition.exactText(email), Duration.ZERO);
            return this;
        }

        @Step("Проверка темы E-mail сообщения")
        public MessageItem checkEmailSubject(final String email) {
            getSelf().$x(".//div[@class='message-item__theme']").shouldHave(Condition.matchText(email), Duration.ZERO);
            return this;
        }
    }
}

