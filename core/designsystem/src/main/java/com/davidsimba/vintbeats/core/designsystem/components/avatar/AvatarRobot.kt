package com.davidsimba.vintbeats.core.designsystem.components.avatar

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.davidsimba.vintbeats.core.designsystem.R

/** Robots disponibles como avatar. [id] es lo que se guarda en las preferencias. */
enum class AvatarRobot(
    val id: String,
    val displayName: String,
    val background: Color,
    @DrawableRes val drawable: Int,
) {
    Bip("bip", "Bip", Color(0xFF1B2238), R.drawable.avatar_robot_bip),
    Bop("bop", "Bop", Color(0xFF341A1E), R.drawable.avatar_robot_bop),
    Zip("zip", "Zip", Color(0xFF132E1C), R.drawable.avatar_robot_zip),
    ;

    companion object {
        val Default = Bip
        fun fromId(id: String?): AvatarRobot = entries.firstOrNull { it.id == id } ?: Default
    }
}
