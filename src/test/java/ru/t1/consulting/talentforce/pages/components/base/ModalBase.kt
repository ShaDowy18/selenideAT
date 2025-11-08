package ru.t1.consulting.talentforce.pages.components.base

import com.codeborne.selenide.Condition
import com.codeborne.selenide.SelenideElement
import io.qameta.allure.Step
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions
import ru.t1.consulting.talentforce.pages.components.interfaces.IButton
import ru.t1.consulting.talentforce.pages.components.interfaces.IModal

abstract class ModalBase(
    finder: () -> SelenideElement,
    override val title: String
) : BaseElement<ModalBase>(finder, "модальное окно $title"), IModal {

    override fun checkHeader(header: String): IModal {
        step("Проверить заголовок модального окна \"{title}\"") {
            self.`$`(".h3").shouldHave(Condition.text(header))
        }
        return this
    }

    override fun clickButton(buttonText: String): IModal {
        step("Клик по кнопке \"$buttonText\" в модальном окне \"$title\"") {
            getButton(buttonText, parentElement = self).click()
        }
        return this
    }

    override fun checkButtonVisible(buttonText: String, expectedVisible: Boolean): IModal {
        step("Проверить, что кнопка \"$buttonText\" в модальном окне \"$title\" ${if (expectedVisible) "видима" else "невидима"}") {
            getButton(buttonText, parentElement = self).checkVisible(expectedVisible)
        }
        return this
    }

    override fun closeWindow() {
        step("Закрыть модальное окно \"{title}\"") {
            self.`$x`(".//button[@aria-label='Close']").click()
            self.shouldNotBe(Condition.visible)
        }
    }

    @Step("Проверить текст модального окна")
    override fun checkText(text: String): ModalBase {
        self.shouldHave(ElementConditions.textContaining(text))
        return this
    }

    override fun isVisible(): Boolean = self.isDisplayed


    /**
     * Абстрактный метод. Отвечает за создание и возврат нужного типа кнопки.
     */
    protected abstract fun getButton(buttonText: String, parentElement: SelenideElement): IButton
}