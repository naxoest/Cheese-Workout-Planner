package com.gymwp.free

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class MainActivityPlanesRemovedUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun bottomNavigation_excludesPlanesAndShowsVisualMuscleSelectorInExercises() {
        composeRule.onNodeWithText("Planes").assertDoesNotExist()
        composeRule.onNodeWithText("Entrenar").assertIsDisplayed()
        composeRule.onNodeWithText("Fatiga").assertIsDisplayed()
        composeRule.onNodeWithText("Ejercicios").assertIsDisplayed()
        composeRule.onNodeWithText("Mi Cuerpo").assertIsDisplayed()
        composeRule.onNodeWithText("Ajustes").assertIsDisplayed()

        // Navegar a Ejercicios y validar selector visual de músculos + filtro de equipamiento en texto
        composeRule.onNodeWithText("Ejercicios").performClick()
        composeRule.onNodeWithTag("visual_muscle_filter_strip").assertIsDisplayed()
        composeRule.onNodeWithText("Todo Equipamiento").assertIsDisplayed()
    }
}
