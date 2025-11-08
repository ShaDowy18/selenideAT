package ru.t1.consulting.talentforce.pages.components.regular

import com.codeborne.selenide.Selenide.`$x`
import com.codeborne.selenide.SelenideElement
import ru.t1.consulting.talentforce.pages.components.base.ButtonBase
import ru.t1.consulting.talentforce.pages.vacancies.VacancyAttachmentPage

class RegularButton private constructor(
    buttonText: String,
    finder: () -> SelenideElement
) : ButtonBase(finder , buttonText) {

    companion object {
        @JvmStatic
        fun byText(text: String): RegularButton {
            return RegularButton(
                buttonText = text,
                finder = { `$x`("//p[contains(normalize-space(text()),'$text')]/ancestor::button") }
            )
        }

        @JvmStatic
        fun byIcon(button: VacancyAttachmentPage.AttachmentButton): RegularButton {
            val buttonText = button.iconName
            return RegularButton(
                buttonText = buttonText,
                finder = { `$x`("//*[contains(@src, '/icons/popup/title/') and contains(@src, '$buttonText.svg')]/ancestor::button") }
            )
        }

        @JvmStatic
        fun byText(text: String, parentElement: SelenideElement): RegularButton {
            return RegularButton(
                buttonText = text,
                finder = { parentElement.`$x`(".//p[normalize-space(text())='$text']/ancestor::button") }
            )
        }

        @JvmStatic
        fun byText(text: String, parentElement: SelenideElement, elementNumber: Int): RegularButton {
            return RegularButton(
                buttonText = text,
                finder = { parentElement.`$x`("(.//p[normalize-space(text())='$text']/ancestor::button)[$elementNumber]") }
            )
        }
    }
}