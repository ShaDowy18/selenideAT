package ru.t1.consulting.talentforce.pages.components.base

import com.codeborne.selenide.SelenideElement
import ru.t1.consulting.talentforce.pages.components.interfaces.IElement

/**
 * Абстрактный базовый класс для всех элементов, не являющихся кнопками.
 * Наследует [BaseElement] и реализует интерфейс [IElement].
 *
 * Этот класс содержит общие методы, применимые к большинству элементов
 * на веб-странице (например, клик, получение текста, проверка видимости).
 *
 * @param finder лямбда-функция для ленивого поиска элемента.
 * @param name имя элемента, которое используется в отчетах и сообщениях об ошибках.
 */
abstract class ElementBase(
    finder: () -> SelenideElement,
    override val name: String
) : BaseElement<ElementBase>(finder, "элемент $name"), IElement