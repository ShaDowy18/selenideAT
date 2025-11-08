package ru.t1.consulting.talentforce.pages.components.shadow

import com.codeborne.selenide.Selectors.shadowDeepCss
import com.codeborne.selenide.Selenide.`$$`
import com.codeborne.selenide.SelenideElement
import ru.t1.consulting.talentforce.pages.components.base.ButtonBase
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.exactText
/**
 * Класс для взаимодействия с кнопкой, которая находится в Shadow DOM.
 * Наследует абстрактный класс [ButtonBase].
 */
class ShadowButton private constructor(
    name: String,
    finder: () -> SelenideElement
) : ButtonBase(finder, name) {

    /**
     * Компаньон-объект для статических методов и констант.
     */
    companion object {
        /**
         * Селектор хост-элемента Shadow DOM для кнопок.
         */
        private const val SHADOW_HOST_SELECTOR = "uwc-button"

        /**
         * Фабричный метод для создания экземпляра ShadowButton по тексту на кнопке.
         *
         * @param text ожидаемый текст на кнопке.
         * @return экземпляр класса [ShadowButton].
         */
        @JvmStatic
        fun byText(text: String): ShadowButton = ShadowButton(
            name = text,
            //todo как уберутся внутренние деревья - поменять на shadowCss
            finder = { `$$`(shadowDeepCss(SHADOW_HOST_SELECTOR)).findBy(exactText(text)) }
        )

        /**
         * Фабричный метод для создания экземпляра ShadowButton по тексту на кнопке
         * внутри заданного родительского элемента.
         *
         * @param text ожидаемый текст на кнопке.
         * @param parentElement родительский элемент, внутри которого будет происходить поиск.
         * @return экземпляр класса [ShadowButton].
         */
        @JvmStatic
        fun byText(text: String, parentElement: SelenideElement): ShadowButton = ShadowButton(
            name = text,
            finder = { parentElement.`$$`(shadowDeepCss(SHADOW_HOST_SELECTOR)).findBy(exactText(text)) }
        )
    }
}