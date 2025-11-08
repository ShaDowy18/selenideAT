package ru.t1.consulting.talentforce.pages.components.shadow

import com.codeborne.selenide.Selectors.shadowDeepCss
import com.codeborne.selenide.Selenide.`$`
import com.codeborne.selenide.SelenideElement
import ru.t1.consulting.talentforce.pages.components.base.ElementBase
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.attributeHasValue

class ShadowAvatar private constructor(
    name: String,
    finder: () -> SelenideElement
) : ElementBase(finder, name) {

    companion object {
        private const val SHADOW_HOST_SELECTOR = "uwc-avatar"

        @JvmStatic
        fun byInitials(initials: String): ShadowAvatar = ShadowAvatar(
            name = "Аватар с инициалами '$initials'",
            finder = { `$`(shadowDeepCss("$SHADOW_HOST_SELECTOR[initials='$initials']")) }
        )
    }

    fun checkSize(expectedSize: String): ShadowAvatar {
        step("Проверить, что размер аватара соответствует: '$expectedSize'") {
            self.shouldHave(attributeHasValue("size", expectedSize))
        }
        return this
    }

    fun checkSrc(expectedSrc: String): ShadowAvatar {
        step("Проверить, что src аватара соответствует: '$expectedSrc'") {
            self.shouldHave(attributeHasValue("src", expectedSrc))
        }
        return this
    }
}