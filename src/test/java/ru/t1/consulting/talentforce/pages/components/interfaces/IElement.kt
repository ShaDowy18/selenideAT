package ru.t1.consulting.talentforce.pages.components.interfaces

import com.codeborne.selenide.SelenideElement

/**
 * Интерфейс-контракт для всех элементов в приложении.
 * Определяет обязательные методы для взаимодействия с элементом.
 */
interface IElement {

    /**
     * Возвращает основной элемент в виде SelenideElement.
     * Это свойство используется для доступа ко всем возможностям Selenide.
     */
    val self: SelenideElement

    /**
     * Кликает по элементу.
     */
    fun click()

    /**
     * Возвращает видимый текст элемента.
     * @return видимый текст элемента в виде строки.
     */
    fun getText(): String

    /**
     * Проверяет, отображается ли элемент на странице.
     * @return `true`, если элемент видим, `false` в противном случае.
     */
    fun isDisplayed(): Boolean

    /**
     * Проверяет, отображается ли элемент на странице.
     * @param expectedVisible `true`, если элемент видим, `false` в противном случае.
     */
    fun checkVisible(expectedVisible: Boolean): IElement
    fun checkClickable(expectedClickable: Boolean): IElement
}