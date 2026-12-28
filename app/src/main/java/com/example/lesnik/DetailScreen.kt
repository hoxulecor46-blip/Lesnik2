package com.example.lesnik

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun DetailScreen(
    area: HuntingArea,
    onBack: () -> Unit
) {

    var showContacts by remember {
        mutableStateOf(false)
    }

    val green = colorResource(R.color.forest)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        // Кнопка возврата
        TextButton(
            onClick = onBack
        ) {

            Text(
                text = "← " +
                        stringResource(R.string.back),
                color = green
            )
        }

        // Название хозяйства
        Text(
            text = area.name,
            fontFamily = FontFamily.Serif,
            fontSize = 28.sp,
            lineHeight = 34.sp
        )

        // Площадь
        Text(
            text = stringResource(
                R.string.area_size,
                area.area
            ),

            color = colorResource(
                R.color.text_secondary
            )
        )

        // Статус сезона
        Text(
            text = stringResource(
                if (area.isOpen)
                    R.string.season_open
                else
                    R.string.season_closed
            ),

            color = green,
            fontWeight = FontWeight.Bold
        )

        // Мини-карта
        HuntingMap(
            areas = listOf(area),
            selectedArea = area,
            compact = true,
            onSelect = {}
        )

        // Кнопка контактов
        OutlinedButton(
            onClick = {
                showContacts = true
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),

            shape = RoundedCornerShape(12.dp)
        ) {

            Text(
                text = stringResource(
                    R.string.contacts
                ),

                color = green
            )
        }

        // Заголовок списка животных
        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = stringResource(
                    R.string.animals
                ),

                fontFamily = FontFamily.Serif,
                fontSize = 22.sp,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = stringResource(
                    R.string.animal_count,
                    area.animals.size
                ),

                fontSize = 13.sp
            )
        }

        // Список животных
        if (area.animals.isEmpty()) {

            Text(stringResource(R.string.empty))

        } else {

            area.animals.forEach { animal ->

                AnimalCard(animal)
            }
        }

        Text(
            text = stringResource(R.string.demo),
            fontSize = 12.sp
        )
    }

    // Всплывающее окно контактов
    if (showContacts) {

        AlertDialog(

            onDismissRequest = {
                showContacts = false
            },

            title = {
                Text(
                    stringResource(
                        R.string.contacts
                    )
                )
            },

            text = {

                Column {

                    Text(
                        text = area.name,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(area.contact)
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showContacts = false
                    }
                ) {

                    Text(
                        stringResource(R.string.close)
                    )
                }
            }
        )
    }
}


// Отдельная карточка животного
@Composable
fun AnimalCard(animal: Animal) {

    val green = colorResource(R.color.forest)
    val beige = colorResource(R.color.beige)
    val white = colorResource(R.color.white)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(14.dp))
            .background(
                colorResource(R.color.card)
            )
            .border(
                1.dp,
                colorResource(R.color.border),
                RoundedCornerShape(14.dp)
            ),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .width(105.dp)
                .fillMaxHeight()
                .background(
                    if (animal.active)
                        green
                    else
                        beige
                )
                .padding(8.dp),

            contentAlignment = Alignment.Center
        ) {

            Text(
                text = animal.category,

                color = if (animal.active)
                    white
                else
                    green,

                fontFamily = FontFamily.Serif,
                fontSize = 14.sp
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(14.dp),

            verticalArrangement =
                Arrangement.spacedBy(5.dp)
        ) {

            Text(
                text = animal.name,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )

            Text(
                text = stringResource(
                    if (animal.active)
                        R.string.season_open
                    else
                        R.string.season_closed
                ),

                fontSize = 13.sp,
                color = green
            )

            Text(
                text = animal.season,
                fontSize = 14.sp
            )
        }
    }
}