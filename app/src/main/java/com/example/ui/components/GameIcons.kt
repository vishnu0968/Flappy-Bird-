package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight inline Material-style vector icons replacing material-icons-extended
 * to keep APK size small and builds fast.
 */
object GameIcons {

    val Shield: ImageVector by lazy {
        materialIcon("Shield") {
            moveTo(12f, 1f)
            lineTo(3f, 5f)
            verticalLineTo(11f)
            curveTo(3f, 16.55f, 6.84f, 21.74f, 12f, 23f)
            curveTo(17.16f, 21.74f, 21f, 16.55f, 21f, 11f)
            verticalLineTo(5f)
            lineTo(12f, 1f)
            close()
        }
    }

    val Speed: ImageVector by lazy {
        materialIcon("Speed") {
            moveTo(20.38f, 8.57f)
            lineTo(19.15f, 10.42f)
            arcTo(8f, 8f, 0f, isMoreThanHalf = false, isPositiveArc = true, 17.46f, 19f)
            horizontalLineTo(6.54f)
            arcTo(8f, 8f, 0f, isMoreThanHalf = false, isPositiveArc = true, 12f, 6f)
            curveTo(13.52f, 6f, 14.96f, 6.43f, 16.2f, 7.18f)
            lineTo(17.95f, 5.83f)
            arcTo(10f, 10f, 0f, isMoreThanHalf = false, isPositiveArc = false, 5.35f, 20.55f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 7f, 21f)
            horizontalLineTo(17f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 18.65f, 20.55f)
            arcTo(10f, 10f, 0f, isMoreThanHalf = false, isPositiveArc = false, 20.38f, 8.57f)
            close()
            moveTo(10.59f, 15.41f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 13.42f, 15.41f)
            lineTo(19.07f, 7.34f)
            lineTo(11.0f, 12.99f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 10.59f, 15.41f)
            close()
        }
    }

    val VolumeUp: ImageVector by lazy {
        materialIcon("VolumeUp") {
            moveTo(3f, 9f)
            verticalLineTo(15f)
            horizontalLineTo(7f)
            lineTo(12f, 20f)
            verticalLineTo(4f)
            lineTo(7f, 9f)
            horizontalLineTo(3f)
            close()
            moveTo(16.5f, 12f)
            curveTo(16.5f, 10.23f, 15.48f, 8.71f, 14f, 7.97f)
            verticalLineTo(16.02f)
            curveTo(15.48f, 15.29f, 16.5f, 13.77f, 16.5f, 12f)
            close()
            moveTo(14f, 3.23f)
            verticalLineTo(5.29f)
            curveTo(16.89f, 6.15f, 19f, 8.83f, 19f, 12f)
            curveTo(19f, 15.17f, 16.89f, 17.85f, 14f, 18.71f)
            verticalLineTo(20.77f)
            curveTo(18.01f, 19.86f, 21f, 16.28f, 21f, 12f)
            curveTo(21f, 7.72f, 18.01f, 4.14f, 14f, 3.23f)
            close()
        }
    }

    val VolumeOff: ImageVector by lazy {
        materialIcon("VolumeOff") {
            moveTo(16.5f, 12f)
            curveTo(16.5f, 10.23f, 15.48f, 8.71f, 14f, 7.97f)
            verticalLineTo(10.18f)
            lineTo(16.45f, 12.63f)
            curveTo(16.48f, 12.43f, 16.5f, 12.22f, 16.5f, 12f)
            close()
            moveTo(19f, 12f)
            curveTo(19f, 12.94f, 18.8f, 13.82f, 18.46f, 14.64f)
            lineTo(19.97f, 16.15f)
            curveTo(20.63f, 14.91f, 21f, 13.5f, 21f, 12f)
            curveTo(21f, 7.72f, 18.01f, 4.14f, 14f, 3.23f)
            verticalLineTo(5.29f)
            curveTo(16.89f, 6.15f, 19f, 8.83f, 19f, 12f)
            close()
            moveTo(4.27f, 3f)
            lineTo(3f, 4.27f)
            lineTo(7.73f, 9f)
            horizontalLineTo(3f)
            verticalLineTo(15f)
            horizontalLineTo(7f)
            lineTo(12f, 20f)
            verticalLineTo(13.27f)
            lineTo(16.25f, 17.52f)
            curveTo(15.58f, 18.04f, 14.83f, 18.45f, 14f, 18.7f)
            verticalLineTo(20.76f)
            curveTo(15.38f, 20.45f, 16.63f, 19.81f, 17.69f, 18.95f)
            lineTo(19.73f, 21f)
            lineTo(21f, 19.73f)
            lineTo(12f, 10.73f)
            lineTo(4.27f, 3f)
            close()
            moveTo(12f, 4f)
            lineTo(9.91f, 6.09f)
            lineTo(12f, 8.18f)
            verticalLineTo(4f)
            close()
        }
    }

    val Pause: ImageVector by lazy {
        materialIcon("Pause") {
            moveTo(6f, 19f)
            horizontalLineTo(10f)
            verticalLineTo(5f)
            horizontalLineTo(6f)
            verticalLineTo(19f)
            close()
            moveTo(14f, 5f)
            verticalLineTo(19f)
            horizontalLineTo(18f)
            verticalLineTo(5f)
            horizontalLineTo(14f)
            close()
        }
    }

    val TouchApp: ImageVector by lazy {
        materialIcon("TouchApp") {
            moveTo(9f, 11.24f)
            verticalLineTo(7.5f)
            curveTo(9f, 6.12f, 10.12f, 5f, 11.5f, 5f)
            reflectiveCurveTo(14f, 6.12f, 14f, 7.5f)
            verticalLineTo(11.24f)
            curveTo(15.21f, 10.43f, 16f, 9.06f, 16f, 7.5f)
            curveTo(16f, 5.01f, 13.99f, 3f, 11.5f, 3f)
            reflectiveCurveTo(7f, 5.01f, 7f, 7.5f)
            curveTo(7f, 9.06f, 7.79f, 10.43f, 9f, 11.24f)
            close()
            moveTo(18.84f, 15.87f)
            lineTo(14.3f, 13.61f)
            curveTo(14.13f, 13.54f, 13.95f, 13.5f, 13.76f, 13.5f)
            horizontalLineTo(13f)
            verticalLineTo(7.5f)
            curveTo(13f, 6.67f, 12.33f, 6f, 11.5f, 6f)
            reflectiveCurveTo(10f, 6.67f, 10f, 7.5f)
            verticalLineTo(18.24f)
            lineTo(6.56f, 17.52f)
            curveTo(6.46f, 17.5f, 6.35f, 17.49f, 6.24f, 17.49f)
            curveTo(5.83f, 17.49f, 5.45f, 17.66f, 5.18f, 17.93f)
            lineTo(4.39f, 18.72f)
            lineTo(9.33f, 23.66f)
            curveTo(9.6f, 23.94f, 9.98f, 24.09f, 10.39f, 24.09f)
            horizontalLineTo(17.18f)
            curveTo(17.93f, 24.09f, 18.56f, 23.54f, 18.67f, 22.8f)
            lineTo(19.42f, 17.53f)
            curveTo(19.51f, 16.84f, 19.3f, 16.17f, 18.84f, 15.87f)
            close()
        }
    }

    val EmojiEvents: ImageVector by lazy {
        materialIcon("EmojiEvents") {
            moveTo(19f, 5f)
            horizontalLineTo(17f)
            verticalLineTo(3f)
            horizontalLineTo(7f)
            verticalLineTo(5f)
            horizontalLineTo(5f)
            curveTo(3.9f, 5f, 3f, 5.9f, 3f, 7f)
            verticalLineTo(8f)
            curveTo(3f, 10.55f, 4.92f, 12.63f, 7.39f, 12.94f)
            curveTo(8.02f, 14.44f, 9.37f, 15.57f, 11f, 15.9f)
            verticalLineTo(19f)
            horizontalLineTo(7f)
            verticalLineTo(21f)
            horizontalLineTo(17f)
            verticalLineTo(19f)
            horizontalLineTo(13f)
            verticalLineTo(15.9f)
            curveTo(14.63f, 15.57f, 15.98f, 14.44f, 16.61f, 12.94f)
            curveTo(19.08f, 12.63f, 21f, 10.55f, 21f, 8f)
            verticalLineTo(7f)
            curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f)
            close()
            moveTo(5f, 8f)
            verticalLineTo(7f)
            horizontalLineTo(7f)
            verticalLineTo(10.82f)
            curveTo(5.84f, 10.4f, 5f, 9.3f, 5f, 8f)
            close()
            moveTo(19f, 8f)
            curveTo(19f, 9.3f, 18.16f, 10.4f, 17f, 10.82f)
            verticalLineTo(7f)
            horizontalLineTo(19f)
            verticalLineTo(8f)
            close()
        }
    }

    val MonetizationOn: ImageVector by lazy {
        materialIcon("MonetizationOn") {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveTo(6.48f, 22f, 12f, 22f)
            reflectiveCurveTo(22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(13.41f, 18.09f)
            verticalLineTo(20f)
            horizontalLineTo(10.74f)
            verticalLineTo(18.07f)
            curveTo(9.03f, 17.71f, 7.58f, 16.61f, 7.47f, 14.67f)
            horizontalLineTo(9.43f)
            curveTo(9.53f, 15.72f, 10.25f, 16.54f, 12.08f, 16.54f)
            curveTo(14.04f, 16.54f, 14.48f, 15.56f, 14.48f, 14.95f)
            curveTo(14.48f, 14.12f, 14.04f, 13.34f, 11.81f, 12.81f)
            curveTo(9.33f, 12.21f, 7.63f, 11.19f, 7.63f, 9.14f)
            curveTo(7.63f, 7.42f, 9.02f, 6.3f, 10.74f, 5.93f)
            verticalLineTo(4f)
            horizontalLineTo(13.41f)
            verticalLineTo(5.95f)
            curveTo(15.27f, 6.4f, 16.2f, 7.81f, 16.26f, 9.34f)
            horizontalLineTo(14.3f)
            curveTo(14.25f, 8.23f, 13.66f, 7.47f, 12.08f, 7.47f)
            curveTo(10.58f, 7.47f, 9.68f, 8.15f, 9.68f, 9.11f)
            curveTo(9.68f, 9.95f, 10.33f, 10.5f, 12.35f, 11.02f)
            curveTo(14.37f, 11.54f, 16.53f, 12.41f, 16.53f, 14.93f)
            curveTo(16.52f, 16.76f, 15.15f, 17.76f, 13.41f, 18.09f)
            close()
        }
    }

    val Palette: ImageVector by lazy {
        materialIcon("Palette") {
            moveTo(12f, 3f)
            curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
            curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
            curveTo(12.83f, 21f, 13.5f, 20.33f, 13.5f, 19.5f)
            curveTo(13.5f, 19.11f, 13.35f, 18.76f, 13.11f, 18.49f)
            curveTo(12.88f, 18.23f, 12.73f, 17.88f, 12.73f, 17.49f)
            curveTo(12.73f, 16.66f, 13.4f, 15.99f, 14.23f, 15.99f)
            horizontalLineTo(16f)
            curveTo(18.76f, 15.99f, 21f, 13.75f, 21f, 10.99f)
            curveTo(21f, 6.58f, 16.97f, 3f, 12f, 3f)
            close()
            moveTo(6.5f, 12f)
            curveTo(5.67f, 12f, 5f, 11.33f, 5f, 10.5f)
            reflectiveCurveTo(5.67f, 9f, 6.5f, 9f)
            reflectiveCurveTo(8f, 9.67f, 8f, 10.5f)
            reflectiveCurveTo(7.33f, 12f, 6.5f, 12f)
            close()
            moveTo(9.5f, 8f)
            curveTo(8.67f, 8f, 8f, 7.33f, 8f, 6.5f)
            reflectiveCurveTo(8.67f, 5f, 9.5f, 5f)
            reflectiveCurveTo(11f, 5.67f, 11f, 6.5f)
            reflectiveCurveTo(10.33f, 8f, 9.5f, 8f)
            close()
            moveTo(14.5f, 8f)
            curveTo(13.67f, 8f, 13f, 7.33f, 13f, 6.5f)
            reflectiveCurveTo(13.67f, 5f, 14.5f, 5f)
            reflectiveCurveTo(16f, 5.67f, 16f, 6.5f)
            reflectiveCurveTo(15.33f, 8f, 14.5f, 8f)
            close()
            moveTo(17.5f, 12f)
            curveTo(16.67f, 12f, 16f, 11.33f, 16f, 10.5f)
            reflectiveCurveTo(16.67f, 9f, 17.5f, 9f)
            reflectiveCurveTo(19f, 9.67f, 19f, 10.5f)
            reflectiveCurveTo(18.33f, 12f, 17.5f, 12f)
            close()
        }
    }

    val Vibration: ImageVector by lazy {
        materialIcon("Vibration") {
            moveTo(0f, 15f)
            horizontalLineTo(2f)
            verticalLineTo(9f)
            horizontalLineTo(0f)
            verticalLineTo(15f)
            close()
            moveTo(3f, 17f)
            horizontalLineTo(5f)
            verticalLineTo(7f)
            horizontalLineTo(3f)
            verticalLineTo(17f)
            close()
            moveTo(22f, 9f)
            verticalLineTo(15f)
            horizontalLineTo(24f)
            verticalLineTo(9f)
            horizontalLineTo(22f)
            close()
            moveTo(19f, 17f)
            horizontalLineTo(21f)
            verticalLineTo(7f)
            horizontalLineTo(19f)
            verticalLineTo(17f)
            close()
            moveTo(16.5f, 3f)
            horizontalLineTo(7.5f)
            curveTo(6.67f, 3f, 6f, 3.67f, 6f, 4.5f)
            verticalLineTo(19.5f)
            curveTo(6f, 20.33f, 6.67f, 21f, 7.5f, 21f)
            horizontalLineTo(16.5f)
            curveTo(17.33f, 21f, 18f, 20.33f, 18f, 19.5f)
            verticalLineTo(4.5f)
            curveTo(18f, 3.67f, 17.33f, 3f, 16.5f, 3f)
            close()
            moveTo(16f, 19f)
            horizontalLineTo(8f)
            verticalLineTo(5f)
            horizontalLineTo(16f)
            verticalLineTo(19f)
            close()
        }
    }

    val PlayCircle: ImageVector by lazy {
        materialIcon("PlayCircle") {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveTo(6.48f, 22f, 12f, 22f)
            reflectiveCurveTo(22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(10f, 16.5f)
            verticalLineTo(7.5f)
            lineTo(16f, 12f)
            lineTo(10f, 16.5f)
            close()
        }
    }

    val GraphicEq: ImageVector by lazy {
        materialIcon("GraphicEq") {
            moveTo(7f, 18f)
            horizontalLineTo(9f)
            verticalLineTo(6f)
            horizontalLineTo(7f)
            verticalLineTo(18f)
            close()
            moveTo(11f, 22f)
            horizontalLineTo(13f)
            verticalLineTo(2f)
            horizontalLineTo(11f)
            verticalLineTo(22f)
            close()
            moveTo(3f, 14f)
            horizontalLineTo(5f)
            verticalLineTo(10f)
            horizontalLineTo(3f)
            verticalLineTo(14f)
            close()
            moveTo(15f, 18f)
            horizontalLineTo(17f)
            verticalLineTo(6f)
            horizontalLineTo(15f)
            verticalLineTo(18f)
            close()
            moveTo(19f, 10f)
            verticalLineTo(14f)
            horizontalLineTo(21f)
            verticalLineTo(10f)
            horizontalLineTo(19f)
            close()
        }
    }

    private inline fun materialIcon(
        name: String,
        block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.NonZero,
            pathBuilder = block
        )
    }.build()
}
