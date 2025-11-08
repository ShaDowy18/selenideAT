package ru.t1.consulting.talentforce.pages.components.shadow

import com.codeborne.selenide.Selectors.shadowDeepCss
import com.codeborne.selenide.Selenide.`$`
import com.codeborne.selenide.SelenideElement
import io.qameta.allure.Step
import ru.t1.consulting.talentforce.pages.components.base.ElementBase
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.notVisible
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.visible

class ShadowAlert private constructor(
    name: String,
    finder: () -> SelenideElement
) : ElementBase(finder, name) {

    /**
     * Компаньон-объект для статических методов и констант.
     */
    companion object {
        /**
         * Селектор хост-элемента Shadow DOM для алертов.
         */
        private const val SHADOW_HOST_SELECTOR = "uwc-alert"

        /**
         * Фабричный метод для создания экземпляра ShadowAlert по тексту,
         * который находится в атрибуте `text` хост-элемента.
         *
         * @param alertText ожидаемый текст алерта.
         * @return экземпляр класса [ShadowAlert].
         */
        @JvmStatic
        fun byText(alertText: String): ShadowAlert = ShadowAlert(
            name = "алерт с текстом '$alertText'",
            finder = {
                `$`(shadowDeepCss("$SHADOW_HOST_SELECTOR[text='$alertText']"))
            }
        )

        /**
         * Фабричный метод для создания экземпляра ShadowAlert по тексту,
         * который находится в атрибуте `text` хост-элемента.
         *
         * @param alertText ожидаемый текст алерта.
         * @return экземпляр класса [ShadowAlert].
         */
        @JvmStatic
        fun byText(alertText: String, parentElement: SelenideElement): ShadowAlert = ShadowAlert(
            name = "алерт с текстом '$alertText'",
            finder = {
                parentElement.`$`(shadowDeepCss("$SHADOW_HOST_SELECTOR[text='$alertText']"))
            }
        )
    }

    /**
     * Проверяет, что алерт видимый.
     * @param expectedVisible `true`, если алерт должен быть виден, `false` в противном случае.
     * @return экземпляр класса [ShadowAlert] для цепочки вызовов.
     */
    @Step("Проверить видимость алерта")
    override fun checkVisible(expectedVisible: Boolean): ShadowAlert {
        self.shouldBe(if (expectedVisible) visible else notVisible)
        return this
    }

    /**
     * Проверяет иконку у алерта.
     * @param iconType тип иконки.
     * @return экземпляр класса [ShadowAlert] для цепочки вызовов.
     */
    @Step("Проверить видимость иконки у алерта")
    fun checkIconVisible(iconType: ShadowIcon.Companion.IconType): ShadowAlert {
        ShadowIcon.byPath(iconType, self).checkVisible(true)
        return this
    }
}