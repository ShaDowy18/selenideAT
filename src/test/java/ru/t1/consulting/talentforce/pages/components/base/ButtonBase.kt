package ru.t1.consulting.talentforce.pages.components.base

import com.codeborne.selenide.SelenideElement
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.clickable
import ru.t1.consulting.talentforce.pages.components.interfaces.IButton

abstract class ButtonBase(
    finder: () -> SelenideElement,
    override val name: String
) : BaseElement<ButtonBase>(finder, "кнопка $name"), IButton {

    override fun doubleClick() {
        step("Двойной клик по элементу '${name}'") {
            self.scrollIntoView("{block: \"center\"}")
                .shouldBe(clickable)
                .doubleClick()
        }
    }
}