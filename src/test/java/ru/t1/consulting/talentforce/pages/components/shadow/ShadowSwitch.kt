package ru.t1.consulting.talentforce.pages.components.shadow

import com.codeborne.selenide.Selectors.shadowDeepCss
import com.codeborne.selenide.Selenide.`$`
import com.codeborne.selenide.SelenideElement
import ru.t1.consulting.talentforce.pages.components.base.SwitchBase

class ShadowSwitch private constructor(
    name: String,
    finder: () -> SelenideElement
) : SwitchBase(finder, name) {

    companion object {
        private const val SHADOW_HOST_SELECTOR = "uwc-switch"

        /**
         * Фабричный метод для создания экземпляра ShadowSwitch по его 'label'.
         *
         * @param label ожидаемый текст у свитчера.
         * @return экземпляр класса [ShadowSwitch].
         */
        @JvmStatic
        fun byLabel(label: String): ShadowSwitch = ShadowSwitch(
            name = "Свитчер с текстом '$label'",
            finder = { `$`(shadowDeepCss("$SHADOW_HOST_SELECTOR[label='$label']")) }
        )
    }
}