package ru.t1.consulting.talentforce.pages.components.base

import com.codeborne.selenide.Selenide
import com.codeborne.selenide.SelenideElement
import io.qameta.allure.Allure
import ru.t1.consulting.talentforce.config.TestConfig
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.clickable
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.exist
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.notClickable
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.notVisible
import ru.t1.consulting.talentforce.pages.components.conditions.ElementConditions.visible
import ru.t1.consulting.talentforce.pages.components.interfaces.IElement
import java.time.Duration

/**
 * Абстрактный базовый класс для всех элементов в приложении.
 * Отвечает за ленивый поиск, хранение SelenideElement, имя элемента,
 * а также за универсальную логику клика.
 *
 * @param finder лямбда-функция, которая выполняет поиск элемента на странице.
 * Элемент будет найден только при первом обращении к свойству `self`.
 * @param name имя элемента, которое будет использоваться в сообщениях об ошибках и отчетах.
 */
abstract class BaseElement<T : BaseElement<T>>(
    private val finder: () -> SelenideElement,
    protected open val name: String
) : IElement {

    var timeout: Duration = Duration.ofMillis(TestConfig.config.timeout())

    @Suppress("UNCHECKED_CAST")
    protected fun thisInstance(): T = this as T

    /**
     * Основной элемент для взаимодействия
     * Ищется только при обращении, с проверкой существования
     */
    override val self: SelenideElement
        get() = finder().should(exist, timeout)

    /**
     * Безопасный элемент для проверок
     * Возвращает null если элемент не существует
     */
    private val safeSelf: SelenideElement?
        get() = try {
            finder().takeIf { it.exists() }
        } catch (_: Exception) {
            null
        }

    /**
     * Универсальный метод клика, который пытается кликнуть по элементу,
     * прокручивая его в центр экрана и используя JavaScript как запасной вариант.
     */
    override fun click() {
        step("Клик по элементу '${name}'") {
            runCatching {
                self.scrollIntoView("{block: \"center\"}")
                    .shouldBe(clickable, timeout)
                    .hover()
                    .click()
            }.getOrElse {
                Selenide.executeJavaScript<Void>("arguments[0].click();", self)
            }
        }
    }

    override fun checkVisible(expectedVisible: Boolean): T {
        step("Проверить, что элемент' \"${name}\" ${if (expectedVisible) "" else "не"} видим") {
            if (expectedVisible) {
                self.shouldBe(visible, timeout)
            } else {
                safeSelf?.shouldBe(notVisible, timeout)
                    ?: Unit
            }
        }
        return thisInstance()
    }

    override fun checkClickable(expectedClickable: Boolean): T {
        step("Проверить, что элемент' \"${name}\" ${if (expectedClickable) "" else "не"} кликабелен") {

            if (expectedClickable) {
                self.shouldBe(clickable, timeout)
            } else {
                safeSelf?.shouldBe(notClickable, timeout)
                    ?: Unit // Если элемент не существует, он не может быть кликабельным.
            }
        }
        return thisInstance()
    }

    fun checkClickable(expectedClickable: Boolean, durationTimeout: Duration): T {
        step("Проверить, что элемент' \"${name}\" ${if (expectedClickable) "" else "не"} кликабелен") {
            timeout = durationTimeout
            if (expectedClickable) {
                self.shouldBe(clickable, timeout)
            } else {
                safeSelf?.shouldBe(notClickable, timeout)
                    ?: Unit // Если элемент не существует, он не может быть кликабельным.
            }
        }
        return thisInstance()
    }

    override fun getText(): String = self.text()
    override fun isDisplayed(): Boolean = safeSelf?.isDisplayed ?: false

    /**
     * Вспомогательный метод для создания Allure-шага.
     */
    protected fun step(stepName: String, action: Allure.ThrowableRunnableVoid) {
        Allure.step(stepName, action)
    }
}