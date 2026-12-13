package com.example.cosmos.entities

object SpecialtyCatalog {
    val names = listOf(
        "Информационные системы и программирование",
        "Эксплуатация беспилотных авиационных систем",
        "Радиотехника",
        "Экономика и бухгалтерский учёт",
        "Техническое обслуживание и ремонт автотранспорта" // <-- добавили пятую
    )

    fun display(value: String): String = when (value) {
        "09.02.07" -> names[0]
        "25.02.08" -> names[1]
        "11.02.16" -> names[2]
        "38.02.01" -> names[3]
        "23.02.03" -> names[4]
        else -> value
    }
}