package com.example.lesnik

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun MapScreen(
    areas: List<HuntingArea>,
    selectedId: Int,
    onSelect: (Int) -> Unit,
    onOpen: (Int) -> Unit
) {

    var filter by rememberSaveable {
        mutableIntStateOf(0)
    }

    val green = colorResource(R.color.forest)

    // Фильтрация угодий
    val visible = areas.filter {

        when (filter) {

            1 -> it.isOpen

            2 -> it.distance <= DataRepository.NEAR_DISTANCE

            else -> true
        }
    }

    // Выбранное угодье
    val selected = visible.find {
        it.id == selectedId
    } ?: visible.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        // Название приложения
        Text(
            text = stringResource(R.string.app_name)
                .uppercase(),

            fontSize = 13.sp,
            letterSpacing = 3.sp,
            color = green
        )

        // Название региона
        Text(
            text = stringResource(R.string.region_name),
            fontSize = 30.sp,
            fontFamily = FontFamily.Serif
        )

        // Фильтры
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState()),

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            val filters = listOf(
                R.string.all,
                R.string.season_open,
                R.string.near
            )

            filters.forEachIndexed { index, res ->

                FilterChip(

                    selected = filter == index,

                    onClick = {
                        filter = index
                    },

                    label = {
                        Text(stringResource(res))
                    },

                    shape = RoundedCornerShape(24.dp),

                    colors = FilterChipDefaults
                        .filterChipColors(

                            selectedContainerColor = green,

                            selectedLabelColor =
                                colorResource(R.color.white)
                        )
                )
            }
        }

        // Интерактивная карта
        if (selected != null) {

            HuntingMap(
                areas = visible,
                selectedArea = selected
            ) { id ->

                onSelect(id)
                onOpen(id)
            }

            Text(
                text = stringResource(R.string.tap_area),
                fontSize = 13.sp,
                color = colorResource(
                    R.color.text_secondary
                )
            )
        }

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        // Заголовок списка
        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = stringResource(
                    R.string.areas_title
                ),

                modifier = Modifier.weight(1f),

                fontFamily = FontFamily.Serif,
                fontSize = 22.sp
            )

            Text(
                text = stringResource(
                    R.string.areas_count,
                    visible.size
                ),

                fontSize = 13.sp,

                color = colorResource(
                    R.color.text_secondary
                )
            )
        }

        // Список всех угодий
        if (visible.isEmpty()) {

            Text(
                text = stringResource(R.string.empty)
            )

        } else {

            visible.forEach { area ->

                AreaCard(

                    area = area,

                    isSelected = area.id == selectedId,

                    onClick = {

                        onSelect(area.id)
                        onOpen(area.id)
                    }
                )
            }
        }

        // Предупреждение об учебных данных
        Text(
            text = stringResource(R.string.demo),
            fontSize = 12.sp,

            color = colorResource(
                R.color.text_secondary
            )
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )
    }
}


// Карточка одного охотничьего угодья
@Composable
fun AreaCard(
    area: HuntingArea,
    isSelected: Boolean,
    onClick: () -> Unit
) {

    val green = colorResource(R.color.forest)
    val white = colorResource(R.color.white)
    val beige = colorResource(R.color.beige)
    val border = colorResource(R.color.border)
    val card = colorResource(R.color.card)
    val lightGreen = colorResource(R.color.light_green)
    val secondary = colorResource(R.color.text_secondary)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(16.dp))
            .background(card)
            .border(
                width = if (isSelected) 2.dp else 1.dp,

                color = if (isSelected)
                    green
                else
                    border,

                shape = RoundedCornerShape(16.dp)
            )
            .clickable {
                onClick()
            }
    ) {

        // Левая часть карточки с номером
        Box(
            modifier = Modifier
                .width(76.dp)
                .fillMaxHeight()
                .background(
                    if (area.isOpen)
                        green
                    else
                        beige
                ),

            contentAlignment = Alignment.Center
        ) {

            Text(
                text = stringResource(
                    R.string.marker,
                    area.id
                ),

                color = if (area.isOpen)
                    white
                else
                    green,

                fontSize = 27.sp,
                fontFamily = FontFamily.Serif
            )
        }

        // Правая часть карточки
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(14.dp),

            verticalArrangement =
                Arrangement.spacedBy(7.dp)
        ) {

            // Статус сезона
            Text(
                text = stringResource(
                    if (area.isOpen)
                        R.string.season_open
                    else
                        R.string.season_closed
                ),

                modifier = Modifier
                    .background(
                        if (area.isOpen)
                            lightGreen
                        else
                            beige,

                        RoundedCornerShape(20.dp)
                    )
                    .padding(
                        horizontal = 9.dp,
                        vertical = 4.dp
                    ),

                fontSize = 12.sp,
                color = green
            )

            // Название хозяйства
            Text(
                text = area.name,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 22.sp
            )

            // Площадь угодья
            Text(
                text = stringResource(
                    R.string.area_size,
                    area.area
                ),

                fontSize = 13.sp,
                color = secondary
            )

            // Список животных
            Text(
                text = area.animals
                    .joinToString { it.name },

                fontSize = 14.sp,
                lineHeight = 18.sp
            )

            // Расстояние и переход
            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = stringResource(
                        R.string.open_area
                    ),

                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = green
                )

                Text(
                    text = stringResource(
                        R.string.distance,
                        area.distance
                    ),

                    fontSize = 13.sp,
                    color = secondary
                )
            }
        }
    }
}