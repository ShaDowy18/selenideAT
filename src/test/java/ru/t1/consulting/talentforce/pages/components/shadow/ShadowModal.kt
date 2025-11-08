package ru.t1.consulting.talentforce.pages.components.shadow

import com.codeborne.selenide.Condition
import com.codeborne.selenide.Selectors.shadowDeepCss
import com.codeborne.selenide.Selenide.`$`
import com.codeborne.selenide.SelenideElement
import ru.t1.consulting.talentforce.pages.components.base.ModalBase
import ru.t1.consulting.talentforce.pages.components.interfaces.IButton

/**
 * Класс для взаимодействия с модальным окном, которое находится в Shadow DOM.
 * Использует фабричные методы для создания экземпляров.
 */
class ShadowModal private constructor(
    title: String,
    finder: () -> SelenideElement
) : ModalBase(finder, title) {

    companion object {
        private const val SHADOW_HOST_SELECTOR = "uwc-modal"

        /**
         * Фабричный метод для создания экземпляра ShadowModal по заголовку
         *
         * @param title видимый заголовок модального окна
         * @return экземпляр класса ShadowModal
         */
        @JvmStatic
        fun byTitle(title: String): ShadowModal {
            return ShadowModal(
                title = title,
                // Finder ищет элемент-хост Shadow DOM, который является корнем модального окна
                finder = { `$`(shadowDeepCss("$SHADOW_HOST_SELECTOR[header-title='$title']")) }
            )
        }
    }

    override fun closeWindow() {
        step("Закрыть модальное окно \"{title}\"") {
            ShadowIcon.byPath(ShadowIcon.Companion.IconType.CROSS, self).click()
            self.shouldNotBe(Condition.visible)

        }
    }

    override fun getButton(buttonText: String, parentElement: SelenideElement): IButton {
        return ShadowButton.byText(buttonText, parentElement)
    }
}

