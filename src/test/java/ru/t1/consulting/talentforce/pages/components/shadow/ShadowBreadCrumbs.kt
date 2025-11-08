package ru.t1.consulting.talentforce.pages.components.shadow

import com.codeborne.selenide.Selectors.shadowDeepCss
import com.codeborne.selenide.Selenide.`$`
import com.codeborne.selenide.SelenideElement
import ru.t1.consulting.talentforce.pages.components.base.ElementBase
import java.util.regex.Pattern

/**
 * Класс для взаимодействия с элементом "хлебные крошки", который находится в Shadow DOM.
 * Наследует абстрактный класс [ElementBase].
 */
class ShadowBreadCrumbs private constructor(
    finder: () -> SelenideElement
) : ElementBase(finder, "Хлебные крошки") {

    companion object {
        /**
         * Селектор хост-элемента Shadow DOM для хлебных крошек.
         */
        private const val SHADOW_HOST_SELECTOR = "uwc-bread-crumbs"

        /**
         * Фабричный метод для создания экземпляра ShadowBreadCrumbs.
         * Поскольку на странице обычно только один такой элемент, он ищется по всей странице.
         *
         * @return экземпляр класса [ShadowBreadCrumbs].
         */
        @JvmStatic
        fun onPage(): ShadowBreadCrumbs = ShadowBreadCrumbs(
            finder = { `$`(shadowDeepCss(SHADOW_HOST_SELECTOR)) }
        )
    }

    /**
     * Проверяет, что путь хлебных крошек содержит указанные имена в правильном порядке.
     *
     * @param expectedNames массив строк с ожидаемыми именами хлебных крошек.
     * @return экземпляр класса [ShadowBreadCrumbs] для цепочки вызовов.
     */
    fun checkPath(vararg expectedNames: String): ShadowBreadCrumbs {
        step("Проверить, что хлебные крошки имеют путь: ${expectedNames.joinToString(" > ")}") {
            val pathAttribute = self.getAttribute("path")
            val actualNames = extractNamesFromJsonString(pathAttribute)

            val errorMessage = "Ожидаемый путь: ${expectedNames.joinToString(" > ")}. " +
                    "Фактический путь: ${actualNames.joinToString(" > ")}"

            // Проверяем, что количество элементов совпадает
            if (actualNames.size != expectedNames.size) {
                throw AssertionError(
                    "Количество хлебных крошек не совпадает. " +
                            "Ожидалось: ${expectedNames.size}, но найдено: ${actualNames.size}. $errorMessage"
                )
            }

            // Проверяем, что имена и порядок совпадают
            expectedNames.forEachIndexed { index, expectedName ->
                if (actualNames[index] != expectedName) {
                    throw AssertionError(
                        "Элемент с индексом $index не совпадает. " +
                                "Ожидалось: '$expectedName', но найдено: '${actualNames[index]}'. $errorMessage"
                    )
                }
            }
        }
        return this
    }

    /**
     * Проверяет, что последний элемент в хлебных крошках имеет указанное имя.
     *
     * @param expectedName ожидаемое имя последнего элемента.
     * @return экземпляр класса [ShadowBreadCrumbs] для цепочки вызовов.
     */
    fun checkLastItem(expectedName: String): ShadowBreadCrumbs {
        step("Проверить, что последний элемент в хлебных крошках: '$expectedName'") {
            val pathAttribute = self.getAttribute("path")
            val actualNames = extractNamesFromJsonString(pathAttribute)

            if (actualNames.isEmpty()) {
                throw AssertionError("Хлебные крошки пусты, но ожидался элемент '$expectedName'.")
            }

            val actualLast = actualNames.last()
            if (actualLast != expectedName) {
                throw AssertionError("Последний элемент не совпадает. Ожидалось: '$expectedName', найдено: '$actualLast'.")
            }
        }
        return this
    }

    /**
     * Вспомогательный метод для извлечения имен из JSON-строки атрибута 'path'.
     *
     * @param jsonString JSON-строка из атрибута 'path'.
     * @return список строк с именами хлебных крошек.
     * @throws IllegalArgumentException если JSON-строка имеет некорректный формат.
     */
    private fun extractNamesFromJsonString(jsonString: String?): List<String> {
        // Проверяем, что строка не пустая и не null
        if (jsonString.isNullOrBlank()) {
            return emptyList()
        }

        // Используем регулярное выражение для поиска всех значений поля "name"
        val names = mutableListOf<String>()
        val pattern = Pattern.compile("\"name\":\"(.*?)\"")
        val matcher = pattern.matcher(jsonString)

        while (matcher.find()) {
            names.add(matcher.group(1))
        }

        return names
    }
}