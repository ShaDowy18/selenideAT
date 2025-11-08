package ru.t1.consulting.talentforce.pages.components.base

import com.codeborne.selenide.SelenideElement
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.attributeHasValue
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.disabled
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.enabled
import ru.t1.consulting.talentforce.pages.components.interfaces.IElement

abstract class FieldBase(
    finder: () -> SelenideElement,
    override val name: String
) : BaseElement<FieldBase>(finder, "поле '$name'"), IElement {

    fun checkEditable(expected: Boolean): FieldBase {
        self.shouldBe(if (expected) enabled else disabled)
        return this
    }

    fun checkPlaceholder(expectedValue: String): FieldBase {
        self.shouldHave(attributeHasValue("placeholder", expectedValue))
        return this
    }

    abstract fun checkCurrentValue(value: String): FieldBase
}