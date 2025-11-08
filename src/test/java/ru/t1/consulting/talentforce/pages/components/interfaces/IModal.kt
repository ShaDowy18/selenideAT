package ru.t1.consulting.talentforce.pages.components.interfaces

import com.codeborne.selenide.SelenideElement

/**
 * Интерфейс-контракт для всех модальных окон в приложении.
 * Определяет обязательные методы для взаимодействия с окном.
 */
interface IModal {

    /**
     * Возвращает главный элемент модального окна в виде SelenideElement.
     */
    val self: SelenideElement

    /**
     * Возвращает заголовок модального окна.
     */
    val title: String

    /**
     * Проверяет, что заголовок модального окна соответствует ожидаемому тексту.
     *
     * @param header ожидаемый заголовок.
     * @return текущий экземпляр модального окна для цепочки вызовов (Fluent Interface).
     */
    fun checkHeader(header: String): IModal

    /**
     * Закрывает модальное окно.
     *
     * @return текущий экземпляр модального окна для цепочки вызовов.
     */
    fun closeWindow()

    /**
     * Проверяет, отображается ли модальное окно на странице.
     *
     * @return `true`, если окно видимо, `false` в противном случае.
     */
    fun isVisible(): Boolean

    /**
     * Проверяет, что основной текст модального окна соответствует ожидаемому тексту.
     *
     * @param text ожидаемый текст в теле модального окна.
     * @return текущий экземпляр модального окна для цепочки вызовов.
     */
    fun checkText(text: String): IModal

    /**
     * Проверяет видимость кнопки с указанным текстом в модальном окне.
     *
     * @param buttonText текст кнопки, видимость которой проверяется.
     * @param expectedVisible ожидаемое состояние видимости кнопки (true - видима, false - не видима).
     * @return текущий экземпляр модального окна для поддержки цепочки вызовов.
     */
    fun checkButtonVisible(buttonText: String, expectedVisible: Boolean): IModal

    /**
     * Выполняет клик по кнопке с указанным текстом в модальном окне.
     *
     * @param buttonText текст кнопки, по которой необходимо кликнуть.
     * @return текущий экземпляр модального окна для поддержки цепочки вызовов.
     */
    fun clickButton(buttonText: String): IModal
}