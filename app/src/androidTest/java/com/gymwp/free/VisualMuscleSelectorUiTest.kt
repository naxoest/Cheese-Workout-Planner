package com.gymwp.free

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.gymwp.free.ui.components.EmptyExerciseFilterState
import com.gymwp.free.ui.components.VisualMuscleFilterStrip
import com.gymwp.free.ui.components.VisualMuscleMultiSelector
import com.gymwp.free.ui.theme.GymWpTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class VisualMuscleSelectorUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun visualMuscleFilterStrip_selectsAndClearsMuscleWithAccessibility() {
        var selectedMuscleId by mutableStateOf<Int?>(null)

        composeRule.setContent {
            GymWpTheme {
                VisualMuscleFilterStrip(
                    selectedMuscleId = selectedMuscleId,
                    onSelectMuscle = { selectedMuscleId = it }
                )
            }
        }

        composeRule.onNodeWithTag("muscle_tile_all").assertIsDisplayed().assertIsSelected()
        composeRule.onNodeWithTag("muscle_tile_1")
            .assertIsDisplayed()
            .assertContentDescriptionContains("Pecho")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(1, selectedMuscleId)
        }
        composeRule.onNodeWithTag("muscle_tile_1").assertIsSelected()

        composeRule.onNodeWithTag("muscle_tile_all").performClick()
        composeRule.runOnIdle {
            assertNull(selectedMuscleId)
        }
    }

    @Test
    fun visualMuscleMultiSelector_togglesSelectionAndHidesExcludedMuscles() {
        var selected by mutableStateOf(setOf(1))

        composeRule.setContent {
            GymWpTheme {
                VisualMuscleMultiSelector(
                    selectedMuscleIds = selected,
                    excludedMuscleIds = setOf(0),
                    tagPrefix = "secondary_muscle",
                    onToggleMuscle = { id ->
                        selected = if (id in selected) selected - id else selected + id
                    }
                )
            }
        }

        composeRule.onNodeWithTag("secondary_muscle_tile_0").assertDoesNotExist()
        composeRule.onNodeWithTag("secondary_muscle_tile_2").performClick()

        composeRule.runOnIdle {
            assertTrue(2 in selected)
        }
    }

    @Test
    fun emptyExerciseFilterState_triggersClearFiltersCallback() {
        var cleared = false

        composeRule.setContent {
            GymWpTheme {
                EmptyExerciseFilterState(onClearFilters = { cleared = true })
            }
        }

        composeRule.onNodeWithText("No se encontraron ejercicios").assertIsDisplayed()
        composeRule.onNodeWithTag("clear_exercise_filters_button").performClick()

        composeRule.runOnIdle {
            assertTrue(cleared)
        }
    }
}
