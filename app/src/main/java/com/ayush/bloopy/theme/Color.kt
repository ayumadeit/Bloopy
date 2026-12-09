package com.ayush.bloopy.theme

import androidx.compose.ui.graphics.Color

object BloopyColors {
    val Lavender = Color(0xFFB98AF5)
    val AquaBlue = Color(0xFF75DCEB)
    val SoftCyan = Color(0xFFA7F0F4)
    val BubblePink = Color(0xFFFF9EC8)
    val CreamWhite = Color(0xFFFFF8F1)
    val OceanBlue = Color(0xFF347FA6)
    val SunshineYellow = Color(0xFFFFD95A)
    val MintGreen = Color(0xFF9BE6C0)

    val DeepInk = Color(0xFF28324B)
    val SoftInk = Color(0xFF5A6785)
    val RingOrange = Color(0xFFFF9B54)
    val SilverTrimLight = Color(0xFFF1F5FA)
    val SilverTrimMid = Color(0xFFD0D9E6)
    val SilverTrimDark = Color(0xFF99A7BD)
}

enum class PhoneSkin(
    val id: String,
    val displayName: String,
    val bodyPrimary: Color,
    val bodyHighlight: Color,
    val bodyShadow: Color,
    val bezelTrim: Color,
    val buttonPrimary: Color,
    val buttonPrimaryDark: Color,
    val centerButtonColor: Color,
    val keyBg: Color,
    val keyBorder: Color,
    val keyText: Color,
    val pegColor: Color,
    val brandTextColor: Color,
    val waterTopColor: Color,
    val waterBottomColor: Color
) {
    SUNSHINE_YELLOW(
        id = "sunshine_yellow",
        displayName = "Sunshine Yellow",
        bodyPrimary = Color(0xFFFFD95A),
        bodyHighlight = Color(0xFFFFEC9E),
        bodyShadow = Color(0xFFE0B22B),
        bezelTrim = Color(0xFFDCE3EE),
        buttonPrimary = Color(0xFF3D86D6),
        buttonPrimaryDark = Color(0xFF225D9E),
        centerButtonColor = Color(0xFFFFC933),
        keyBg = Color(0xFF3A82D0),
        keyBorder = Color(0xFF2860A1),
        keyText = Color(0xFFFFF8F1),
        pegColor = Color(0xFFF3C32E),
        brandTextColor = Color(0xFF2D659E),
        waterTopColor = Color(0xFFBDF7FA),
        waterBottomColor = Color(0xFF75DCEB)
    ),
    OCEAN_BLUE(
        id = "ocean_blue",
        displayName = "Ocean Blue",
        bodyPrimary = Color(0xFF52A8D8),
        bodyHighlight = Color(0xFF8FD0F2),
        bodyShadow = Color(0xFF2F7CA8),
        bezelTrim = Color(0xFFE5EEF6),
        buttonPrimary = Color(0xFF75DCEB),
        buttonPrimaryDark = Color(0xFF347FA6),
        centerButtonColor = Color(0xFFFFD95A),
        keyBg = Color(0xFF2E6E99),
        keyBorder = Color(0xFF1F4E70),
        keyText = Color(0xFFFFF8F1),
        pegColor = Color(0xFFFF9B54),
        brandTextColor = Color(0xFFFFF8F1),
        waterTopColor = Color(0xFFC5F8FC),
        waterBottomColor = Color(0xFF6CD2E8)
    ),
    BUBBLEGUM_PINK(
        id = "bubblegum_pink",
        displayName = "Bubblegum Pink",
        bodyPrimary = Color(0xFFFF9EC8),
        bodyHighlight = Color(0xFFFFC7E0),
        bodyShadow = Color(0xFFDE6E9F),
        bezelTrim = Color(0xFFF4EDF4),
        buttonPrimary = Color(0xFF68CBE8),
        buttonPrimaryDark = Color(0xFF3B95B8),
        centerButtonColor = Color(0xFFFFD95A),
        keyBg = Color(0xFFEF6DA8),
        keyBorder = Color(0xFFC64B84),
        keyText = Color(0xFFFFF8F1),
        pegColor = Color(0xFF69CFE9),
        brandTextColor = Color(0xFF913665),
        waterTopColor = Color(0xFFC4F6FA),
        waterBottomColor = Color(0xFF82E2EE)
    ),
    LAVENDER_DREAM(
        id = "lavender_dream",
        displayName = "Lavender Dream",
        bodyPrimary = Color(0xFFB98AF5),
        bodyHighlight = Color(0xFFD6B9FB),
        bodyShadow = Color(0xFF8F5ED4),
        bezelTrim = Color(0xFFECE9F7),
        buttonPrimary = Color(0xFF75DCEB),
        buttonPrimaryDark = Color(0xFF3E9AB0),
        centerButtonColor = Color(0xFFFF9EC8),
        keyBg = Color(0xFF8E5CD4),
        keyBorder = Color(0xFF673AA8),
        keyText = Color(0xFFFFF8F1),
        pegColor = Color(0xFFFF9EC8),
        brandTextColor = Color(0xFF4F2B87),
        waterTopColor = Color(0xFFC5F7FA),
        waterBottomColor = Color(0xFF7EE0EE)
    ),
    MINT_GREEN(
        id = "mint_green",
        displayName = "Mint Green",
        bodyPrimary = Color(0xFF9BE6C0),
        bodyHighlight = Color(0xFFC7F5DD),
        bodyShadow = Color(0xFF62BF90),
        bezelTrim = Color(0xFFE8F4EE),
        buttonPrimary = Color(0xFF4DAAD6),
        buttonPrimaryDark = Color(0xFF2B7BA3),
        centerButtonColor = Color(0xFFFF9EC8),
        keyBg = Color(0xFF55B688),
        keyBorder = Color(0xFF398C64),
        keyText = Color(0xFFFFF8F1),
        pegColor = Color(0xFFFF8AB8),
        brandTextColor = Color(0xFF236647),
        waterTopColor = Color(0xFFC6F9F7),
        waterBottomColor = Color(0xFF79E4DE)
    ),
    MIDNIGHT_PURPLE(
        id = "midnight_purple",
        displayName = "Midnight Purple",
        bodyPrimary = Color(0xFF584488),
        bodyHighlight = Color(0xFF7D67B2),
        bodyShadow = Color(0xFF38295E),
        bezelTrim = Color(0xFFD5D2E4),
        buttonPrimary = Color(0xFFFF7AA8),
        buttonPrimaryDark = Color(0xFFC84979),
        centerButtonColor = Color(0xFF75DCEB),
        keyBg = Color(0xFF6E57A8),
        keyBorder = Color(0xFF47347A),
        keyText = Color(0xFFFFF8F1),
        pegColor = Color(0xFFFF86B4),
        brandTextColor = Color(0xFFEAE2FF),
        waterTopColor = Color(0xFFA6EEF6),
        waterBottomColor = Color(0xFF5FC7DD)
    );

    companion object {
        fun fromId(id: String): PhoneSkin = entries.firstOrNull { it.id == id } ?: LAVENDER_DREAM
    }
}
