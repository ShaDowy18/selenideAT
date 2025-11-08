package ru.t1.consulting.talentforce.pages.components.shadow

import com.codeborne.selenide.Selectors.shadowDeepCss
import com.codeborne.selenide.Selenide.`$`
import com.codeborne.selenide.SelenideElement
import ru.t1.consulting.talentforce.pages.components.base.ElementBase

class ShadowIcon private constructor(
    name: String,
    finder: () -> SelenideElement
) : ElementBase(finder, name) {

    /**
     * Компаньон-объект для статических методов и констант.
     */
    companion object {
        /**
         * Селектор хост-элемента Shadow DOM для иконок.
         */
        private const val SHADOW_HOST_SELECTOR = "uwc-icon"

        /**
         * Перечисление возможных типов иконок.
         *
         */
        enum class IconType(val svgName: String) {
            /**
             * Иконка-крестик
             */
            CROSS("cross"),

            /**
             * Иконка ошибки.
             */
            ERROR("error"),

            /**
             * Иконка успешного выполнения.
             */
            SUCCESS("success")
        }

        /**
         * Фабричный метод для создания экземпляра ShadowIcon по атрибуту 'svg-path'.
         *
         * @param type ожидаемый путь к SVG.
         * @return экземпляр класса [ShadowIcon].
         */
        @JvmStatic
        fun byPath(type: IconType): ShadowIcon = ShadowIcon(
            name = "Иконка с SVG-путем '${type.svgName}'",
            finder = { `$`(shadowDeepCss("$SHADOW_HOST_SELECTOR[svg-path='${type.svgName}']")) }
        )

        /**
         * Фабричный метод для создания экземпляра ShadowIcon по атрибуту 'svg-path'.
         *
         * @param type ожидаемый путь к SVG.
         * @return экземпляр класса [ShadowIcon].
         */
        @JvmStatic
        fun byPath(type: IconType, parentElement: SelenideElement): ShadowIcon = ShadowIcon(
            name = "Иконка с SVG-путем '$type.svgName'",
            finder = { parentElement.`$`(shadowDeepCss("$SHADOW_HOST_SELECTOR[svg-path='${type.svgName}']")) }
        )
    }
}