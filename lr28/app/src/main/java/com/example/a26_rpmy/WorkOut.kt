package com.example.a26_rpmy

data class Workout(
    val id: Long,
    val name: String,
    val exercises: List<String>
)

object WorkoutRepository {
    val workouts = listOf(
        Workout(
            id = 1L,
            name = "День груди",
            exercises = listOf("Жим Лежа 4 на 12", "Армейский жим сидя 4 на 12", "Махи в сторону 3 на 10-12")
        ),
        Workout(
            id = 2L,
            name = "День спины",
            exercises = listOf("Подтягивания на максимум 3 подхода", "Тяга горизонтального блока 4 на 10-12", "Тяга вертикального блока 3 на 10-12")
        ),
        Workout(
            id = 3L,
            name = "День ног",
            exercises = listOf("Приседания 4 на 10", "Жим ногами 4 на 12", "Разгибания ног 3 на 15")
        ),
        Workout(
            id = 4L,
            name = "День плеч",
            exercises = listOf("Жим штанги стоя 4 на 10", "Махи гантелями 3 на 12", "Тяга штанги к подбородку 3 на 12")
        )
    )

    fun getWorkoutById(id: Long): Workout? {
        return workouts.find { it.id == id }
    }
}