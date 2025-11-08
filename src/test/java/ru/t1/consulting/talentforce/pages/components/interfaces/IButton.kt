package ru.t1.consulting.talentforce.pages.components.interfaces

/**
 * Интерфейс-контракт для всех кнопок в приложении.
 * Наследует базовые методы от IElement и добавляет специфичные для кнопок.
 */
interface IButton : IElement {

    /**
     * Выполняет двойной клик по элементу.
     */
    fun doubleClick()
}