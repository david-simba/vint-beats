package com.davidsimba.vintbeats.core.designsystem.theme

import androidx.compose.foundation.shape.GenericShape

/** Hexágono con puntas a izquierda y derecha: el botón de play del estilo Futuristic. */
val HexagonShape = GenericShape { size, _ ->
    moveTo(size.width * 0.25f, size.height * 0.03f)
    lineTo(size.width * 0.75f, size.height * 0.03f)
    lineTo(size.width, size.height * 0.5f)
    lineTo(size.width * 0.75f, size.height * 0.97f)
    lineTo(size.width * 0.25f, size.height * 0.97f)
    lineTo(0f, size.height * 0.5f)
    close()
}
