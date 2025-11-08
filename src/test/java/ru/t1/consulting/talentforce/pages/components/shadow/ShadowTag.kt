package ru.t1.consulting.talentforce.pages.components.shadow

import com.codeborne.selenide.Selectors.shadowDeepCss
import com.codeborne.selenide.Selenide.`$`
import com.codeborne.selenide.SelenideElement
import ru.t1.consulting.talentforce.pages.components.base.ElementBase
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.attributeHasValue

class ShadowTag private constructor(
    name: String,
    finder: () -> SelenideElement
) : ElementBase(finder, name) {

    companion object {
        private const val SHADOW_HOST_SELECTOR = "uwc-tag"

        enum class TagType(val typeName: String) {
            BLACK("black"),
            BLUE("blue")
        }

        @JvmStatic
        fun byLabel(label: String): ShadowTag = ShadowTag(
            name = "Тег с текстом '$label'",
            finder = { `$`(shadowDeepCss("$SHADOW_HOST_SELECTOR[label='$label']")) }
        )
    }

    fun checkType(expectedType: TagType): ShadowTag {
        step("Проверить, что тег имеет тип '$expectedType'") {
            self.shouldHave(attributeHasValue("type", expectedType.typeName))
        }
        return this
    }

    fun checkLabel(expectedText: String): ShadowTag {
        step("Проверить, что тег имеет текст '$expectedText'") {
            self.shouldHave(attributeHasValue("label", expectedText))
        }
        return this
    }
}