package ru.t1.consulting.talentforce.pages.components.shadow

import com.codeborne.selenide.Selectors.shadowDeepCss
import com.codeborne.selenide.Selenide.`$$`
import com.codeborne.selenide.SelenideElement
import io.qameta.allure.Step
import ru.t1.consulting.talentforce.pages.components.base.ElementBase
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.attributeHasValue
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.exactText

/**
 * Класс для взаимодействия с элементом uwc-link, который находится в Shadow DOM.
 */
class ShadowLink private constructor(
    name: String,
    finder: () -> SelenideElement
) : ElementBase(finder, name) {

    companion object {
        private const val SHADOW_HOST_SELECTOR = "uwc-link"

        @JvmStatic
        fun byText(text: String): ShadowLink = ShadowLink(
            name = "Ссылка с текстом '$text'",
            finder = { `$$`(shadowDeepCss(SHADOW_HOST_SELECTOR)).findBy(exactText(text)) }
        )
    }

    @Step("Проверить атрибут 'href' у ссылки")
    fun checkHref(expectedHref: String): ShadowLink {
        self.shouldHave(attributeHasValue("href", expectedHref))
        return this
    }

    @Step("Проверить атрибут 'target' у ссылки")
    fun checkTarget(expectedTarget: String): ShadowLink {
        self.shouldHave(attributeHasValue("target", expectedTarget))
        return this
    }

    @Step("Кликнуть по ссылке")
    override fun click() {
        self.click()
    }
}
