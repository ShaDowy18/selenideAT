package ru.t1.consulting.talentforce.pages.candidates.duplication

import com.codeborne.selenide.Selectors.shadowDeepCss
import com.codeborne.selenide.Selenide.`$`
import com.codeborne.selenide.SelenideElement
import lombok.Getter
import ru.t1.consulting.talentforce.pages.components.base.ElementBase
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.exactText

class ComparingBlock private constructor(
    name: String,
    finder: () -> SelenideElement
) : ElementBase(finder, name) {

    /**
     * Внутренний класс, представляющий блок с информацией о кандидате и дубле.
     */
    inner class AlertBlock internal constructor(
        name: String,
        finder: () -> SelenideElement
    ) : ElementBase(finder, name) {
        // Здесь методы, специфичные для этого блока
    }

    /**
     * Внутренний класс, представляющий блок с общей информацией о кандидате.
     */
    inner class GeneralBlock internal constructor(
        name: String,
        finder: () -> SelenideElement
    ) : ElementBase(finder, name) {

        fun checkFullName(type: CandidateType, expectedName: String): GeneralBlock {
            step("Проверить полное имя кандидата \"${type.typeName}\": \"${expectedName}\"") {
                generalBlock.self.`$x`("(.//h5)[${type.index}]").shouldHave(exactText(expectedName))
            }
            return this
        }

        fun checkDateOfBirth(type: CandidateType, expectedDate: String): GeneralBlock {
            step("Проверить дату рождения кандидата \"${type.typeName}\": \"${expectedDate}\"") {
                generalBlock.self.`$x`(".//span[normalize-space(text())='Дата рождения']/following::span[${type.index}]")
                    .shouldHave(exactText(expectedDate))
            }
            return this
        }

        fun checkLocation(type: CandidateType, expectedLocation: String): GeneralBlock {
            step("Проверить локацию кандидата \"${type.typeName}\": \"${expectedLocation}\"") {
                generalBlock.self.`$x`(".//span[normalize-space(text())='Локация']/following::span[${type.index}]")
                    .shouldHave(exactText(expectedLocation))
            }
            return this
        }
    }


    /**
     * Внутренний класс, представляющий блок с контактной информацией о кандидате.
     */
    inner class CommunicationBlock internal constructor(
        name: String,
        finder: () -> SelenideElement
    ) : ElementBase(finder, name) {

        fun checkCommunication(
            type: CandidateType,
            communicationType: CommunicationType,
            expectedValue: String
        ): CommunicationBlock {
            step("Проверить средство связи \"${communicationType.communicationName}\" у кандидата \"${type.typeName}\": \"${expectedValue}\"") {
                communicationBlock.self.`$x`(".//span[text()='${communicationType.communicationName}']/following-sibling::span[${type.index}]")
                    .shouldHave(exactText(expectedValue))
            }
            return this
        }
    }

    // Свойства для доступа к внутренним блокам
    @Getter
    val generalBlock = GeneralBlock(
        name = "Блок с общей информацией",
        finder = { self.`$x`(".//div[@data-key='generalBlock']") }
    )

    @Getter
    val communicationBlock = CommunicationBlock(
        name = "Блок с контактной информацией",
        finder = { self.`$x`(".//div[@data-key='communicationBlock']") }
    )

    @Getter
    val alertBlock = AlertBlock(
        name = "Блок с уведомлениями",
        finder = { self.`$x`(".//div[@data-key='alertBlock']") }
    )

    /**
     * Перечисление для определения типа кандидата.
     */
    enum class CandidateType(val index: Int, val typeName: String) {
        MAIN(1, "Основной"),
        POTENTIAL(2, "Возможный")
    }

    /**
     * Перечисление для определения типа кандидата.
     */
    enum class CommunicationType(val communicationName: String) {
        PHONE("Телефон"),
        TELEGRAM("Telegram"),
        EMAIL("Почта"),

    }

    /**
     * Компаньон-объект для статических фабричных методов.
     */
    companion object {
        private const val SHADOW_HOST_SELECTOR = "uwc-scrollbar"


        /**
         * Единый фабричный метод для создания экземпляра [ComparingBlock].
         *
         * @return экземпляр класса [ComparingBlock] со всеми инициализированными под-блоками.
         */
        @JvmStatic
        fun create(): ComparingBlock = ComparingBlock(
            name = "Страница сравнения кандидатов",
            finder = { `$`(shadowDeepCss(SHADOW_HOST_SELECTOR)) }
        )
    }
}