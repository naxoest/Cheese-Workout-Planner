package com.gymwp.free.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymwp.free.R
import com.gymwp.free.domain.MuscleCatalog
import com.gymwp.free.ui.theme.*

data class MuscleVisualSpec(
    val muscleId: Int,
    val shortLabel: String,
    val fullLabel: String,
    val isBackView: Boolean,
    @DrawableRes val baseDrawableRes: Int?,
    @DrawableRes val highlightDrawableRes: Int?
)

/**
 * Biyección visual estilo Leap Fitness Group entre cada grupo muscular (0..16)
 * y su ilustración anatómica frontal/posterior con resaltado del músculo involucrado.
 */
object MuscleVisualCatalog {
    val ALL_SPECS: List<MuscleVisualSpec> = listOf(
        MuscleVisualSpec(0, "Hombros", MuscleCatalog.getName(0), false, R.drawable.muscle_front_base, R.drawable.muscle_front_3),
        MuscleVisualSpec(1, "Pecho", MuscleCatalog.getName(1), false, R.drawable.muscle_front_base, R.drawable.muscle_front_4),
        MuscleVisualSpec(2, "Bíceps", MuscleCatalog.getName(2), false, R.drawable.muscle_front_base, R.drawable.muscle_front_5),
        MuscleVisualSpec(3, "Antebrazos", MuscleCatalog.getName(3), false, R.drawable.muscle_front_base, R.drawable.muscle_front_6),
        MuscleVisualSpec(4, "Abdomen", MuscleCatalog.getName(4), false, R.drawable.muscle_front_base, R.drawable.muscle_front_7),
        MuscleVisualSpec(5, "Oblicuos", MuscleCatalog.getName(5), false, R.drawable.muscle_front_base, R.drawable.muscle_front_8),
        MuscleVisualSpec(6, "Cuádriceps", MuscleCatalog.getName(6), false, R.drawable.muscle_front_base, R.drawable.muscle_front_15),
        MuscleVisualSpec(7, "Aductores", MuscleCatalog.getName(7), false, R.drawable.muscle_front_base, R.drawable.muscle_front_11),
        MuscleVisualSpec(8, "Abductores", MuscleCatalog.getName(8), false, R.drawable.muscle_front_base, R.drawable.muscle_front_10),
        MuscleVisualSpec(9, "Trapecio", MuscleCatalog.getName(9), true, R.drawable.muscle_back_base, R.drawable.muscle_back_3),
        MuscleVisualSpec(10, "Tríceps", MuscleCatalog.getName(10), true, R.drawable.muscle_back_base, R.drawable.muscle_back_2),
        MuscleVisualSpec(11, "Dorsales", MuscleCatalog.getName(11), true, R.drawable.muscle_back_base, R.drawable.muscle_back_7),
        MuscleVisualSpec(12, "Lumbares", MuscleCatalog.getName(12), true, R.drawable.muscle_back_base, R.drawable.muscle_back_14),
        MuscleVisualSpec(13, "Glúteos", MuscleCatalog.getName(13), true, R.drawable.muscle_back_base, R.drawable.muscle_back_5),
        MuscleVisualSpec(14, "Isquios", MuscleCatalog.getName(14), true, R.drawable.muscle_back_base, R.drawable.muscle_back_15),
        MuscleVisualSpec(15, "Gemelos", MuscleCatalog.getName(15), true, R.drawable.muscle_back_base, R.drawable.muscle_back_0),
        MuscleVisualSpec(16, "Cardio", MuscleCatalog.getName(16), false, null, null)
    )
}

@Composable
private fun MuscleVisualTile(
    shortLabel: String,
    accessibilityLabel: String,
    isSelected: Boolean,
    accentColor: Color,
    @DrawableRes baseDrawableRes: Int?,
    @DrawableRes highlightDrawableRes: Int?,
    isAllTile: Boolean = false,
    isCardioTile: Boolean = false,
    showCheckBadge: Boolean = false,
    tileWidth: Dp = 72.dp,
    imageSize: Dp = 52.dp,
    testTagValue: String,
    onClick: () -> Unit
) {
    val isLight = LocalGymPalette.current.isLight
    val silhouetteTint = remember(isLight, isSelected) {
        when {
            isSelected && isLight -> Color(0xFFB5A9A2)
            isSelected -> Color(0xFF6B7B74)
            isLight -> Color(0xFFD5CDC7)
            else -> Color(0xFF47554F)
        }
    }
    val containerBg = if (isSelected) accentColor.copy(alpha = 0.18f) else GymSurfaceElevated
    val borderColor = if (isSelected) accentColor else GymBorder

    Column(
        modifier = Modifier
            .width(tileWidth)
            .clip(RoundedCornerShape(14.dp))
            .background(containerBg)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp)
            )
            .semantics(mergeDescendants = true) {
                role = Role.Tab
                selected = isSelected
                contentDescription = accessibilityLabel
            }
            .testTag(testTagValue)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(imageSize),
            contentAlignment = Alignment.Center
        ) {
            when {
                isCardioTile -> {
                    Box(
                        modifier = Modifier
                            .size(imageSize - 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) accentColor.copy(alpha = 0.24f)
                                else accentColor.copy(alpha = 0.12f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsRun,
                            contentDescription = null,
                            tint = if (isSelected) accentColor else accentColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                isAllTile -> {
                    Image(
                        painter = painterResource(id = R.drawable.muscle_front_base),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(
                            if (isSelected) accentColor else silhouetteTint
                        ),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                baseDrawableRes != null -> {
                    Image(
                        painter = painterResource(id = baseDrawableRes),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(silhouetteTint),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (highlightDrawableRes != null) {
                        Image(
                            painter = painterResource(id = highlightDrawableRes),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(
                                if (isSelected) accentColor else accentColor.copy(alpha = 0.78f)
                            ),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            if (showCheckBadge && isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = shortLabel,
            color = if (isSelected) accentColor else GymTextPrimary,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Selector visual horizontal de grupos musculares (selección única) estilo Leap Fitness Group.
 * Usado en las secciones "Ejercicios" y "Añadir Ejercicio".
 */
@Composable
fun VisualMuscleFilterStrip(
    selectedMuscleId: Int?,
    onSelectMuscle: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    includeAllOption: Boolean = true,
    accentColor: Color = GymOrange
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("visual_muscle_filter_strip"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        if (includeAllOption) {
            item(key = "muscle_all") {
                val allSelected = selectedMuscleId == null
                MuscleVisualTile(
                    shortLabel = "Todos",
                    accessibilityLabel = if (allSelected) {
                        "Todos los grupos musculares, seleccionado"
                    } else {
                        "Mostrar todos los grupos musculares"
                    },
                    isSelected = allSelected,
                    accentColor = accentColor,
                    baseDrawableRes = R.drawable.muscle_front_base,
                    highlightDrawableRes = null,
                    isAllTile = true,
                    testTagValue = "muscle_tile_all",
                    onClick = { onSelectMuscle(null) }
                )
            }
        }

        items(
            items = MuscleVisualCatalog.ALL_SPECS,
            key = { it.muscleId }
        ) { spec ->
            val isSelected = selectedMuscleId == spec.muscleId
            MuscleVisualTile(
                shortLabel = spec.shortLabel,
                accessibilityLabel = if (isSelected) {
                    "Grupo muscular ${spec.fullLabel}, seleccionado"
                } else {
                    "Filtrar por grupo muscular ${spec.fullLabel}"
                },
                isSelected = isSelected,
                accentColor = accentColor,
                baseDrawableRes = spec.baseDrawableRes,
                highlightDrawableRes = spec.highlightDrawableRes,
                isCardioTile = spec.muscleId == 16,
                testTagValue = "muscle_tile_${spec.muscleId}",
                onClick = {
                    onSelectMuscle(if (isSelected) null else spec.muscleId)
                }
            )
        }
    }
}

/**
 * Selector visual horizontal de grupos musculares (selección múltiple) estilo Leap Fitness Group.
 * Usado al crear o editar ejercicios propios ("Músculos Principales" y "Músculos Secundarios").
 */
@Composable
fun VisualMuscleMultiSelector(
    selectedMuscleIds: Set<Int>,
    onToggleMuscle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    excludedMuscleIds: Set<Int> = emptySet(),
    accentColor: Color = FatigueRed,
    tagPrefix: String = "multi_muscle"
) {
    val visibleSpecs = remember(excludedMuscleIds) {
        MuscleVisualCatalog.ALL_SPECS.filterNot { it.muscleId in excludedMuscleIds }
    }

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("${tagPrefix}_selector"),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        items(
            items = visibleSpecs,
            key = { it.muscleId }
        ) { spec ->
            val isSelected = spec.muscleId in selectedMuscleIds
            MuscleVisualTile(
                shortLabel = spec.shortLabel,
                accessibilityLabel = if (isSelected) {
                    "${spec.fullLabel}, seleccionado"
                } else {
                    "Seleccionar ${spec.fullLabel}"
                },
                isSelected = isSelected,
                accentColor = accentColor,
                baseDrawableRes = spec.baseDrawableRes,
                highlightDrawableRes = spec.highlightDrawableRes,
                isCardioTile = spec.muscleId == 16,
                showCheckBadge = true,
                tileWidth = 68.dp,
                imageSize = 46.dp,
                testTagValue = "${tagPrefix}_tile_${spec.muscleId}",
                onClick = { onToggleMuscle(spec.muscleId) }
            )
        }
    }
}

/**
 * Estado vacío reutilizable cuando los filtros de músculo/equipamiento/búsqueda no arrojan resultados.
 */
@Composable
fun EmptyExerciseFilterState(
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GymCardBg)
            .border(1.dp, GymBorder, RoundedCornerShape(16.dp))
            .padding(20.dp)
            .testTag("empty_exercise_filter_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.FilterAltOff,
            contentDescription = "Sin resultados para los filtros seleccionados",
            tint = GymOrange,
            modifier = Modifier.size(32.dp)
        )
        Text(
            text = "No se encontraron ejercicios",
            color = GymTextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Prueba limpiando el grupo muscular, el equipamiento o el texto de búsqueda.",
            color = GymTextSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(GymOrange.copy(alpha = 0.16f))
                .border(1.dp, GymOrange.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                .clickable(onClick = onClearFilters)
                .testTag("clear_exercise_filters_button")
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Limpiar filtros",
                color = GymOrange,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}
