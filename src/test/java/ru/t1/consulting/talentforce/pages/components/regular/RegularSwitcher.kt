package ru.t1.consulting.talentforce.pages.components.regular

import com.codeborne.selenide.Selenide.`$x`
import com.codeborne.selenide.SelenideElement
import ru.t1.consulting.talentforce.pages.components.base.SwitchBase

class RegularSwitcher private constructor(
    name: String,
    finder: () -> SelenideElement
) : SwitchBase(finder , name) {

    companion object {
        @JvmStatic
        fun byName(name: String): RegularSwitcher {
            return RegularSwitcher(
                name = name,
                finder = { `$x`("//div[@role='switch' and ./*[@name='$name']]") }
            )
        }
        @JvmStatic
        fun byText(text: String): RegularSwitcher {
            return RegularSwitcher(
                name = text,
                finder = { `$x`("//div[@role='switch' and //child::*[normalize-space(.)='$text']]") }
            )
        }
    }
}