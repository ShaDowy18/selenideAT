package ru.t1.consulting.talentforce.pages.components.conditions

import com.codeborne.selenide.CollectionCondition
import com.codeborne.selenide.Condition

object ElementConditions {

    /**
     * Существование элемента
     */
    val exist = Condition.exist.because("элемент должен быть существовать")
    val notExist = Condition.not(exist).because("элемент не должен существовать")

    /**
     * Видимость
     */
    val visible = Condition.visible.because("элемент должен быть видимым")
    val notVisible = Condition.hidden.because("элемент не должен быть видимым")

    /**
     * Доступность
     */
    val enabled = Condition.enabled.because("элемент должен быть включён (enabled)")
    val disabled = Condition.disabled.because("элемент не должен быть включён")

    /**
     * Кликабельность
     */
    val clickable = Condition.clickable.because("элемент должен быть кликабельным (видимый и доступный)")
    val notClickable = Condition.not(clickable).because("элемент не кликабельный")

    /**
     * Проверяет, что коллекция содержит более 0 элементов (то есть непуста).
     */
    val collectionNotEmpty = CollectionCondition.sizeGreaterThan(0)
        .because("коллекция должна содержать хотя бы один элемент (не пустая)")!!

    fun exactText(expected: String) =
        Condition.exactText(expected).because("текст элемента должен быть точно '$expected'")

    fun textContaining(substring: String) =
        Condition.text(substring).because("текст элемента должен содержать '$substring'")

    /**
     * Проверяет, что свитчер включен.
     */
    val isSwitchedOn = attributeMatching("class", ".*is-checked.*")
        .because("свитчер должен быть включен")

    /**
     * Проверяет, что свитчер выключен.
     */
    val isSwitchedOff = Condition.not(isSwitchedOn)
        .because("свитчер должен быть выключен")

    fun attributeMatching(attr: String, regex: String) =
        Condition.attributeMatching(attr, regex)
            .because("аттрибут '$attr' элемента должен содержать '$regex'")

    fun attributeHasValue(attr: String, value: String) =
        Condition.attribute(attr, value)
            .because("аттрибут '$attr' элемента должен содержать '$value'")

}
