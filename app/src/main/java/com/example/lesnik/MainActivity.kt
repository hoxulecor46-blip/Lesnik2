package com.example.lesnik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            MaterialTheme(

                colorScheme = lightColorScheme(

                    primary = colorResource(
                        R.color.forest
                    ),

                    background = colorResource(
                        R.color.background
                    ),

                    surface = colorResource(
                        R.color.card
                    ),

                    onBackground = colorResource(
                        R.color.text_main
                    ),

                    onSurface = colorResource(
                        R.color.text_main
                    ),

                    outline = colorResource(
                        R.color.border
                    )
                )
            ) {

                LesnikApp()
            }
        }
    }
}


@Composable
fun LesnikApp() {

    val context = LocalContext.current

    // Выбранное на карте угодье
    var selectedId by rememberSaveable {
        mutableStateOf(2)
    }

    // null — карта, число — карточка угодья
    var openedAreaId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    // Счётчик повторных запросов
    var retryCounter by remember {
        mutableStateOf(0)
    }

    // Состояние интерфейса
    var uiState by remember(
        openedAreaId,
        retryCounter
    ) {
        mutableStateOf<UiState>(UiState.Loading)
    }


    LaunchedEffect(openedAreaId, retryCounter) {

        uiState = UiState.Loading

        try {

            val result = DataRepository.loadAreas(
                context = context,
                areaId = openedAreaId
            )

            uiState = if (result.isEmpty()) {

                UiState.Empty

            } else {

                UiState.Success(result)
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            uiState = UiState.Error
        }
    }

    // Системная кнопка Назад
    BackHandler(
        enabled = openedAreaId != null
    ) {

        openedAreaId = null
    }

    Surface(

        modifier = Modifier.fillMaxSize(),

        color = MaterialTheme.colorScheme.background
    ) {

        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {

            when (val state = uiState) {

                UiState.Loading -> {

                    LoadingScreen()
                }

                UiState.Error -> {

                    MessageScreen(
                        message = stringResource(
                            R.string.error
                        ),

                        onRetry = {
                            retryCounter++
                        }
                    )
                }

                UiState.Empty -> {

                    MessageScreen(
                        message = stringResource(
                            R.string.empty
                        ),

                        onRetry = {
                            retryCounter++
                        }
                    )
                }

                is UiState.Success -> {

                    if (openedAreaId == null) {

                        MapScreen(

                            areas = state.areas,

                            selectedId = selectedId,

                            onSelect = { id ->
                                selectedId = id
                            },

                            onOpen = { id ->
                                openedAreaId = id
                            }
                        )

                    } else {

                        DetailScreen(

                            area = state.areas.first(),

                            onBack = {
                                openedAreaId = null
                            }
                        )
                    }
                }
            }
        }
    }
}


// Экран загрузки
@Composable
fun LoadingScreen() {

    Column(

        modifier = Modifier.fillMaxSize(),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        CircularProgressIndicator(
            color = colorResource(R.color.forest)
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text = stringResource(R.string.loading),
            fontSize = 18.sp
        )
    }
}



@Composable
fun MessageScreen(
    message: String,
    onRetry: () -> Unit
) {

    Column(

        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Text(
            text = message,
            fontSize = 20.sp
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Button(
            onClick = onRetry
        ) {

            Text(stringResource(R.string.retry))
        }
    }
}