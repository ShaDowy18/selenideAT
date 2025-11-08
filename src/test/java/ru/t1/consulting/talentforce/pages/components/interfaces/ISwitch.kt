package ru.t1.consulting.talentforce.pages.components.interfaces

interface ISwitch {
    val name: String
    fun checkState(expectedState: Boolean) : ISwitch
    fun toggle()
    fun setState(desiredState: Boolean) : ISwitch
}