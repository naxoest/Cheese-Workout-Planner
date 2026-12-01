package com.gymwp.free.domain

import com.gymwp.free.data.CatalogExercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseCatalogFilterTest {

    private fun buildMuscleVector(vararg primaryIds: Int): String {
        val chars = CharArray(17) { '0' }
        primaryIds.forEach { id ->
            if (id in 0..16) chars[id] = '3'
        }
        return String(chars)
    }

    private val sampleCatalog = listOf(
        CatalogExercise(
            id = 1,
            name = "Press de Banca con Barra",
            description = "Pecho compuesto",
            muscles = buildMuscleVector(1, 10),
            equipment = listOf("Barra", "Banco"),
            gifAssetPath = "gifs/ex_1.gif"
        ),
        CatalogExercise(
            id = 2,
            name = "Aperturas con Mancuernas",
            description = "Aislamiento pectoral",
            muscles = buildMuscleVector(1),
            equipment = listOf("Mancuernas", "Banco"),
            gifAssetPath = "gifs/ex_2.gif"
        ),
        CatalogExercise(
            id = 3,
            name = "Dominadas Pronas",
            description = "Espalda con peso corporal",
            muscles = buildMuscleVector(11, 2),
            equipment = listOf("Peso Corporal", "Barra Fija"),
            gifAssetPath = "gifs/ex_3.gif"
        ),
        CatalogExercise(
            id = 10001,
            name = "Prensa Hack Propia",
            description = "Máquina personalizada",
            muscles = buildMuscleVector(6),
            equipment = listOf("Aparato / Máquina"),
            gifAssetPath = ""
        )
    )

    @Test
    fun filterByVisualMuscleGroup_returnsMatchingExercisesOnly() {
        val state = ExerciseFilterState(selectedMuscleId = 1) // Pecho
        val result = ExerciseCatalogFilter.filter(sampleCatalog, state)

        assertEquals(listOf(1, 2), result.map { it.id })
    }

    @Test
    fun filterByEquipmentText_preservesTextFilteringAndCombinesWithMuscle() {
        val state = ExerciseFilterState(
            selectedMuscleId = 1,
            selectedEquipment = "Mancuernas"
        )
        val result = ExerciseCatalogFilter.filter(sampleCatalog, state)

        assertEquals(listOf(2), result.map { it.id })
    }

    @Test
    fun filterByNormalizedSearchQuery_ignoresAccentsAndCase() {
        val state = ExerciseFilterState(searchQuery = "prónas")
        val result = ExerciseCatalogFilter.filter(sampleCatalog, state)

        assertEquals(listOf(3), result.map { it.id })
    }

    @Test
    fun filterByFavoritesAndCustom_appliesCorrectly() {
        val customOnly = ExerciseCatalogFilter.filter(
            catalog = sampleCatalog,
            state = ExerciseFilterState(onlyCustom = true)
        )
        assertEquals(listOf(10001), customOnly.map { it.id })

        val favOnly = ExerciseCatalogFilter.filter(
            catalog = sampleCatalog,
            state = ExerciseFilterState(onlyFavorites = true),
            favoriteIds = setOf(2, 3)
        )
        assertEquals(listOf(2, 3), favOnly.map { it.id })
    }

    @Test
    fun filterWithExcludedIdsAndEmptyResult_clearsCleanly() {
        val emptyState = ExerciseFilterState(
            selectedMuscleId = 6,
            selectedEquipment = "Mancuernas"
        )
        assertTrue(emptyState.hasActiveFilters)
        assertTrue(ExerciseCatalogFilter.filter(sampleCatalog, emptyState).isEmpty())

        val cleared = emptyState.clearAll()
        assertFalse(cleared.hasActiveFilters)
        val fullMinusExcluded = ExerciseCatalogFilter.filter(
            catalog = sampleCatalog,
            state = cleared,
            excludeExerciseIds = setOf(1)
        )
        assertEquals(listOf(2, 3, 10001), fullMinusExcluded.map { it.id })
    }
}
