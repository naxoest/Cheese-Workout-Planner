package com.gymwp.free.domain

import com.gymwp.free.data.CatalogExercise
import com.gymwp.free.data.normalizeForSearch

/**
 * Estado inmutable de filtros del catálogo de ejercicios y del selector "Añadir Ejercicio".
 */
data class ExerciseFilterState(
    val searchQuery: String = "",
    val selectedMuscleId: Int? = null,
    val selectedEquipment: String? = null,
    val onlyFavorites: Boolean = false,
    val onlyCustom: Boolean = false
) {
    val hasActiveFilters: Boolean
        get() = searchQuery.isNotBlank() ||
            selectedMuscleId != null ||
            selectedEquipment != null ||
            onlyFavorites ||
            onlyCustom

    fun clearAll(): ExerciseFilterState = ExerciseFilterState()
}

/**
 * Motor puro y testeable de filtrado de ejercicios por grupo muscular, equipamiento,
 * búsqueda normalizada, favoritos y ejercicios personalizados.
 */
object ExerciseCatalogFilter {
    val STANDARD_EQUIPMENT_OPTIONS: List<String> = listOf(
        "Mancuernas",
        "Barra",
        "Aparato / Máquina",
        "Polea / Cable",
        "Máquina Smith",
        "Peso Corporal",
        "Barra Fija",
        "Banco",
        "TRX / Suspensión",
        "Pelota Suiza",
        "Tobillera / Peso Libre"
    )

    fun filter(
        catalog: List<CatalogExercise>,
        state: ExerciseFilterState,
        favoriteIds: Set<Int> = emptySet(),
        excludeExerciseIds: Set<Int> = emptySet()
    ): List<CatalogExercise> {
        val normalizedQuery = state.searchQuery.normalizeForSearch()
        val muscleId = state.selectedMuscleId
        val equipment = state.selectedEquipment

        return catalog.filter { exercise ->
            val notExcluded = exercise.id !in excludeExerciseIds
            val matchesQuery = normalizedQuery.isBlank() ||
                exercise.name.normalizeForSearch().contains(normalizedQuery)
            val matchesMuscle = muscleId == null ||
                (muscleId in 0 until exercise.muscles.length && exercise.muscles[muscleId] >= '2')
            val matchesEquipment = equipment == null || exercise.equipment.contains(equipment)
            val matchesFavorites = !state.onlyFavorites || exercise.id in favoriteIds
            val matchesCustom = !state.onlyCustom || exercise.id >= 10000

            notExcluded &&
                matchesQuery &&
                matchesMuscle &&
                matchesEquipment &&
                matchesFavorites &&
                matchesCustom
        }
    }
}
