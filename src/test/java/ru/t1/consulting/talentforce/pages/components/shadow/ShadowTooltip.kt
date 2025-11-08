package ru.t1.consulting.talentforce.pages.components.shadow

import com.codeborne.selenide.Selectors.shadowDeepCss
import com.codeborne.selenide.Selenide.`$$`
import com.codeborne.selenide.SelenideElement
import io.qameta.allure.Step
import ru.t1.consulting.talentforce.pages.components.base.ElementBase
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.exactText
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.textContaining

/**
 * Класс для взаимодействия с элементом uwc-tooltip, который находится в Shadow DOM.
 */
class ShadowTooltip private constructor(
    name: String,
    finder: () -> SelenideElement
) : ElementBase(finder, name) {

    companion object {
        private const val SHADOW_HOST_SELECTOR = "uwc-tooltip"

        @JvmStatic
        fun byLabel(label: String): ShadowTooltip = ShadowTooltip(
            name = "Тултип для элемента '$label'",
            finder = { `$$`(shadowDeepCss(SHADOW_HOST_SELECTOR)).findBy(exactText(label)) }
        )
    }

    @Step("Навести курсор на тултип")
    fun hover(): ShadowTooltip {
        self.hover()
        return this
    }

    @Step("Проверить текст в тултипе: '{expectedText}'")
    fun checkTooltipText(expectedText: String): ShadowTooltip {
        // Проверяем, что тултип содержит ожидаемый текст в слоте 'content'
        self.`$`("[slot='content']").shouldHave(textContaining(expectedText))
        return this
    }
}