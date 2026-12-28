package com.example.lesnik

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.Color
import android.view.MotionEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import java.io.File

@Composable
fun HuntingMap(
    areas: List<HuntingArea>,
    selectedArea: HuntingArea,
    compact: Boolean = false,
    onSelect: (Int) -> Unit
) {
    val context = LocalContext.current
    val links = LocalUriHandler.current
    val green = colorResource(R.color.forest).toArgb()
    val sand = colorResource(R.color.beige).toArgb()
    val white = colorResource(R.color.white)
    val choose by rememberUpdatedState(onSelect)
    val map = remember(context, compact) {
        Configuration.getInstance().apply {
            userAgentValue = "LesnikTverStudent/1.0 (" + context.packageName + ")"
            osmdroidBasePath = File(context.filesDir, "osm").apply { mkdirs() }
            osmdroidTileCache = File(context.cacheDir, "tiles").apply { mkdirs() }
        }
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setTilesScaledToDpi(true)
            setMultiTouchControls(true)
            setMinZoomLevel(5.0)
            setMaxZoomLevel(17.0)
            controller.setZoom(if (compact) 8.4 else 6.8)
            controller.setCenter(
                if (compact) selectedArea.center() else GeoPoint(57.05, 34.4)
            )

            setOnTouchListener { view, event ->
                val moving = event.actionMasked != MotionEvent.ACTION_UP &&
                        event.actionMasked != MotionEvent.ACTION_CANCEL
                view.parent?.requestDisallowInterceptTouchEvent(moving)
                false
            }
        }
    }

    DisposableEffect(map) {
        map.onResume()
        onDispose {
            map.onPause()
            map.onDetach()
        }
    }

    val labels = areas.map { stringResource(R.string.marker, it.id) }
    DisposableEffect(map, areas, selectedArea.id, labels, green, sand) {
        val density = context.resources.displayMetrics.density
        val shapes = areas.map { area ->
            val selected = selectedArea.id == area.id
            val base = if (area.isOpen) green else sand
            Polygon(map).apply {
                setPoints(area.boundary.map { GeoPoint(it.lat, it.lon) })
                fillPaint.color = Color.argb(
                    if (selected) 145 else 75,
                    Color.red(base), Color.green(base), Color.blue(base)
                )
                outlinePaint.color = green
                outlinePaint.strokeWidth = density * (if (selected) 3f else 1.5f)
                setOnClickListener { _, _, _ ->
                    if (!compact) choose(area.id)
                    true
                }
            }
        }
        val markers = areas.mapIndexed { i, area ->
            val selected = area.id == selectedArea.id
            Marker(map).apply {
                position = area.center()
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)

                val size = (36 * density).toInt()

                val bitmap = Bitmap.createBitmap(
                    size,
                    size,
                    Bitmap.Config.ARGB_8888
                )

                val canvas = Canvas(bitmap)

                val paint = Paint(Paint.ANTI_ALIAS_FLAG)

                val center = size / 2f


                paint.color = if (selected)
                    green
                else
                    white.toArgb()

                paint.style = Paint.Style.FILL

                canvas.drawCircle(
                    center,
                    center,
                    center - 2 * density,
                    paint
                )


                paint.color = green
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 1.5f * density

                canvas.drawCircle(
                    center,
                    center,
                    center - 2 * density,
                    paint
                )


                paint.style = Paint.Style.FILL

                paint.color = if (selected)
                    white.toArgb()
                else
                    green

                paint.textSize = 15f * density
                paint.textAlign = Paint.Align.CENTER
                paint.typeface = Typeface.DEFAULT_BOLD

                val textY = center -
                        (paint.descent() + paint.ascent()) / 2f

                canvas.drawText(
                    area.id.toString(),
                    center,
                    textY,
                    paint
                )


                icon = BitmapDrawable(
                    context.resources,
                    bitmap
                )
                setOnMarkerClickListener { _, _ ->
                    if (!compact) choose(area.id)
                    true
                }
            }
        }
        map.overlays.addAll(shapes)
        map.overlays.addAll(markers)
        map.invalidate()
        onDispose {
            map.overlays.removeAll(markers.toSet())
            map.overlays.removeAll(shapes.toSet())
        }
    }

    Box(Modifier.fillMaxWidth().aspectRatio(if (compact) 2.2f else 1f)
        .clip(RoundedCornerShape(16.dp))) {
        AndroidView(factory = { map }, modifier = Modifier.fillMaxSize())
        Text(
            text = stringResource(R.string.osm_credit),
            fontSize = 11.sp, lineHeight = 14.sp,
            color = colorResource(R.color.forest),
            modifier = Modifier.align(Alignment.BottomStart)
                .background(white.copy(alpha = 0.94f))
                .clickable { links.openUri("https://www.openstreetmap.org/copyright") }
                .padding(4.dp)
        )
        Text(
            text = stringResource(R.string.demo_areas),
            color = colorResource(R.color.forest),
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.TopStart)
                .background(white.copy(alpha = 0.94f)).padding(5.dp)
        )
    }
}

private fun HuntingArea.center() = GeoPoint(
    boundary.map { it.lat }.average(),
    boundary.map { it.lon }.average()
)
