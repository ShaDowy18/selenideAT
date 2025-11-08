package ru.t1.consulting.talentforce.pages.components.base

import com.codeborne.selenide.SelenideElement
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.isSwitchedOff
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.isSwitchedOn
import ru.t1.consulting.talentforce.pages.components.interfaces.ISwitch

abstract class SwitchBase(
    finder: () -> SelenideElement,
    override val name: String
) : ElementBase(finder, "свитчер $name"), ISwitch {

    override fun checkState(expectedState: Boolean): ISwitch {
        step("Проверить, что переключатель \"$name\" ${if (expectedState) "включен" else "выключен"}") {
            self.shouldBe(if (expectedState) isSwitchedOn else isSwitchedOff)
        }
        return this
    }

    override fun toggle() {
        step("Переключить состояние свитчера \"$name\"") {
            click()
        }
    }

    override fun setState(desiredState: Boolean): ISwitch {
        step("Установить переключатель \"$name\" в состояние ${if (desiredState) "включен" else "выключен"}") {
            val currentState = self.has(if (desiredState) isSwitchedOn else isSwitchedOff)
            if (!currentState) {
                click()
                self.shouldBe(if (desiredState) isSwitchedOn else isSwitchedOff)
            }
        }
        return this
    }

}