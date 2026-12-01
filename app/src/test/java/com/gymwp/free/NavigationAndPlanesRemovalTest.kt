package com.gymwp.free

import com.gymwp.free.domain.MuscleCatalog
import com.gymwp.free.ui.components.MuscleVisualCatalog
import com.gymwp.free.ui.theme.AppThemeOption
import com.gymwp.free.ui.theme.ChristmasThemeConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class NavigationAndPlanesRemovalTest {

    @Test
    fun bottomNavTabs_doNotContainPlanesOrExplore() {
        val labels = BottomNavTab.entries.map { it.label }
        val names = BottomNavTab.entries.map { it.name }

        assertFalse("La pestaña 'Planes' debe estar eliminada", labels.contains("Planes"))
        assertFalse("La ruta 'EXPLORE' debe estar eliminada", names.contains("EXPLORE"))
        assertEquals(
            listOf("Entrenar", "Fatiga", "Ejercicios", "Mi Cuerpo", "Ajustes"),
            labels
        )
    }

    @Test
    fun muscleVisualCatalog_coversAllMusclesWithAnatomyDrawables() {
        assertEquals(MuscleCatalog.ALL_MUSCLES.size, MuscleVisualCatalog.ALL_SPECS.size)
        val anatomicalSpecs = MuscleVisualCatalog.ALL_SPECS.filter { it.muscleId in 0..15 }
        assertEquals(16, anatomicalSpecs.size)
        anatomicalSpecs.forEach { spec ->
            assertNotNull("Falta drawable base para ${spec.shortLabel}", spec.baseDrawableRes)
            assertNotNull("Falta drawable resaltado para ${spec.shortLabel}", spec.highlightDrawableRes)
        }
    }

    @Test
    fun christmasThemeConfig_activeInDecemberAndRevertsAfterJanuarySixth() {
        val dec24 = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 24) }
        val jan07 = Calendar.getInstance().apply { set(2027, Calendar.JANUARY, 7) }

        assertTrue(ChristmasThemeConfig.isChristmasSeason(dec24))
        assertFalse(ChristmasThemeConfig.isChristmasSeason(jan07))
        assertEquals(5, AppThemeOption.selectableEntries.size)
    }
}
