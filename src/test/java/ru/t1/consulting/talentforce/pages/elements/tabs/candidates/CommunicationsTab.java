package ru.t1.consulting.talentforce.pages.elements.tabs.candidates;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.utils.MoscowDateAndTimeConverter;

import java.time.Duration;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;

public class CommunicationsTab extends Element {

    ElementsCollection messagesList = $$x("//div[contains(@class,'message-item message')]");
    SelenideElement messagesBlock = $x("//div[@class='messages messages--scrollable']");
    SelenideElement buttonStartDialog = $x("//button[contains(@class,'start-dialog-btn')]");
    SelenideElement buttonCheckDialog = $x("//button[contains(@class,'check-dialog-btn')]");
    SelenideElement textAreaNewMessage = $x("//div[@class='new-message']//textarea");
    SelenideElement buttonSendMessage = $x("//button[@class='new-message__enter enter-btn']");

    public CommunicationsTab() {
        super($x("//div[@id='pane-communications']"));
    }

    /**
     * Работа с вкладкой "Коммуникации"
     **/

    @Step("Проверить, что отображается надпись \"Список сообщений пуст, вы можете отправить кандидату первое сообщение\"")
    public void checkNoMessage() {
        $x("//div[@class='communications']")
                .shouldHave(text("Список сообщений пуст.  Вы можете отправить кандидату первое сообщение"));
    }

    @Step("Проверка отображения списка сообщений")
    public CommunicationsTab checkListMessage() {
        messagesList.shouldHave(CollectionCondition.sizeGreaterThan(0), Duration.ofSeconds(15));
        return this;
    }

    @Step("Проверка, что количество отображаемых сообщений = {countMessages}")
    public CommunicationsTab checkCountMessages(int countMessages) {
        messagesList.shouldHave(CollectionCondition.size(countMessages));
        return this;
    }

    @Step("Прокрутить скролл-бар к первым сообщениям")
    public CommunicationsTab scrollToBeginningMessages(int countMessages) {
        int initialSize = messagesList.size();
        int countScroll = 0;
        final int maxScroll = 5;
        while (messagesList.size() < countMessages && countScroll < maxScroll) {
            messagesList.first().scrollIntoView(true).shouldBe(enabled, Duration.ofSeconds(15));
            executeJavaScript("arguments[0].scrollTop = 0;", messagesBlock);
            sleep(5000);
            if (messagesList.size() == initialSize) {
                countScroll++;
            } else {
                countScroll = 0;
                initialSize = messagesList.size();
            }
            messagesList.last().scrollIntoView(true).shouldBe(enabled, Duration.ofSeconds(15));
        }
        return this;
    }


    @Step("Прокрутить скролл-бар к сообщению {maxEntries}")
    public CommunicationsTab scrollToMessages(int maxEntries) {
        (messagesList.get(maxEntries - 1)).scrollIntoView(false);
        return this;
    }

    @Step("Клик по кнопке \"Нажмите, чтобы начать диалог\"")
    public CommunicationsTab clickStartDialog() {
        buttonStartDialog.click();
        Selenide.sleep(1000);
        return this;
    }

    @Step("Клик по кнопке \"Нажмите, чтобы проверить канал\"")
    public void clickCheckDialog() {
        buttonCheckDialog.click();
    }

    @Step("Проверка отображение и цвета кнопки \"Нажмите, чтобы начать диалог\"")
    public CommunicationsTab checkVisibleColorStartDialog() {
        buttonStartDialog.shouldBe(Condition.visible.because("Кнопка \"Нажмите, чтобы начать диалог\""));
        buttonStartDialog.shouldHave(Condition.cssValue("background-color", "rgba(55, 66, 75, 1)").because("Проверка цвета кнопки"));
        return this;
    }

    @Step("Проверка отображение и цвета кнопки \"Нажмите, чтобы проверить канал\"")
    public CommunicationsTab checkVisibleColorCheckDialog() {
        buttonCheckDialog.shouldBe(Condition.visible.because("Кнопка \"Нажмите, чтобы проверить канал\""));
        buttonCheckDialog.shouldHave(Condition.cssValue("background-color", "rgba(255, 198, 51, 1)").because("Проверка цвета кнопки"));
        return this;
    }

    @Step("Ввести новое сообщение")
    public CommunicationsTab inputNewMessage(String textMessage) {
        textAreaNewMessage.shouldBe(Condition.visible);
        editText(textAreaNewMessage, textMessage);
        return this;
    }

    @Step("Отправить сообщение")
    public void sendMessage() {
        buttonSendMessage.click();
    }

    public MessageBlock getMessage(int numberMessage) {
        return new MessageBlock(numberMessage);
    }

    public MessageBlock getMessage(String textMessage) {
        return new MessageBlock(textMessage);
    }

    public static class MessageBlock extends Element {
        public MessageBlock(int numberMessage) {
            super($$x("//div[contains(@class,'message-item message')]").get(numberMessage));
        }

        public MessageBlock(String textMessage) {
            super($x("//div[@class='message-item message' and .//div[text()='" + textMessage + "']]"));
        }

        @Step("Проверить, что отображается автор - {author}, дата и время сообщения, канал коммуникации - {communicationChannel}")
        public void checkMessage(TypeMessage type) {
            getSelf().$x(".//div[@class='message-item__info']").shouldHave(text(type.type))
                    .shouldHave(text(MoscowDateAndTimeConverter.formatDDMMYYYY()));
        }

        @Step("Проверить, что отображается кнопка \"Показать полностью\" (для сообщений более 300 px)")
        public void checkShowFullButton() {
            getSelf().$x(".//span[contains(@class, 'message-item__show-more')]").shouldBe(Condition.visible).shouldHave(text("Раскрыть"));
        }

        public enum TypeMessage {
            WHATS_APP("WhatsApp"),
            TELEGRAM("Telegram");

            private final String type;

            TypeMessage(String type) {
                this.type = type;
            }
        }

    }
}
