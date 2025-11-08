package ru.t1.consulting.talentforce.pages.components.regular

import com.codeborne.selenide.Selenide
import com.codeborne.selenide.Selenide.`$x`
import com.codeborne.selenide.SelenideElement
import io.qameta.allure.Step
import ru.t1.consulting.talentforce.pages.components.base.ModalBase
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.visible
import ru.t1.consulting.talentforce.pages.components.interfaces.IButton
import java.time.Duration.ofSeconds

class RegularModal private constructor(
    title: String,
    finder: () -> SelenideElement
) : ModalBase(finder, title) {

    companion object {
        // Фабричный метод для создания окна по имени с дефолтной стратегией
        @JvmStatic
        fun byTitle(title: String) = RegularModal(
            title = title,
            finder = { `$x`(SearchStrategy.ROOT_ELEMENT.xpath.format(title)).shouldBe(visible, ofSeconds(10)) }
        )

        // Фабричный метод для создания окна по имени и указанной стратегии
        @JvmStatic
        fun byTitle(title: String, searchStrategy: SearchStrategy) = RegularModal(
            title = title,
            finder = { `$x`(searchStrategy.xpath.format(title)).shouldBe(visible, ofSeconds(10)) }
        )

        // Фабричный метод для создания окна на основе уже существующего SelenideElement
        @JvmStatic
        fun byElement(element: SelenideElement) = RegularModal(
            title = "Модальное окно", // Имя по умолчанию
            finder = { element }
        )
    }

    /**
     * Проверка кликабельности кнопки в модальном окне
     */
    @Step("Проверить кликабельность кнопки \"{buttonName}\"")
    fun checkButtonClickable(buttonName: String, expectedClickable: Boolean): RegularModal {
        RegularButton.byText(buttonName, parentElement = self).checkClickable(expectedClickable)
        return this
    }

    @Step("Клик по кнопке \"{buttonName}\" и переход на новую страницу")
    fun <F> clickButton(buttonName: String, pageClass: Class<F>): F {
        RegularButton.byText(buttonName, parentElement = self).click()
        return Selenide.page(pageClass)
    }

    enum class SearchStrategy(val xpath: String) {
        INNER_ELEMENT("//div[@role='dialog' and .//*[contains(@class, 'dialog__title') and normalize-space(text())='%s']]"),
        ROOT_ELEMENT("(//div[@role='dialog' and contains(@aria-label, '%s')])[last()]");
    }
    override fun getButton(buttonText: String, parentElement: SelenideElement): IButton {
        return RegularButton.byText(buttonText, parentElement)
    }
}