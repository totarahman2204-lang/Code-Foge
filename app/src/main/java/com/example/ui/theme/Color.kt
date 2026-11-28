package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Brand Accents
val ForgeCyan = Color(0xFF38BDF8)
val ForgeViolet = Color(0xFF818CF8)
val ForgeEmerald = Color(0xFF34D399)
val ForgeAmber = Color(0xFFFBBF24)
val ForgeRose = Color(0xFFFB7185)

// Dark Base Colors
val DarkSlateBg = Color(0xFF0B0F17)
val DarkSlateSurface = Color(0xFF111827)
val DarkSlateElevated = Color(0xFF1E293B)
val DarkSlateBorder = Color(0xFF283548)

// Light Base Colors
val LightBg = Color(0xFFF8FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightElevated = Color(0xFFF1F5F9)
val LightBorder = Color(0xFFE2E8F0)

data class EditorThemePalette(
    val id: String,
    val name: String,
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val gutterBackground: Color,
    val gutterText: Color,
    val activeLineBackground: Color,
    val activeLineNumber: Color,
    val selectionBackground: Color,
    val searchMatchBackground: Color,
    val borderColor: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    // Syntax token colors
    val keyword: Color,
    val type: Color,
    val string: Color,
    val number: Color,
    val comment: Color,
    val function: Color,
    val tag: Color,
    val attribute: Color,
    val operator: Color,
    val annotation: Color
)

object EditorThemes {
    val TokyoNight = EditorThemePalette(
        id = "tokyo_night",
        name = "Tokyo Night",
        isDark = true,
        background = Color(0xFF0F111A),
        surface = Color(0xFF161926),
        surfaceElevated = Color(0xFF1E2233),
        gutterBackground = Color(0xFF0C0E15),
        gutterText = Color(0xFF4B5578),
        activeLineBackground = Color(0xFF1A1E2E),
        activeLineNumber = Color(0xFF7AA2F7),
        selectionBackground = Color(0x443D59A1),
        searchMatchBackground = Color(0x66E0AF68),
        borderColor = Color(0xFF252A40),
        textPrimary = Color(0xFFC0CAF5),
        textSecondary = Color(0xFF787C99),
        accent = Color(0xFF7AA2F7),
        keyword = Color(0xFFBB9AF7),
        type = Color(0xFF2AC3DE),
        string = Color(0xFF9ECE6A),
        number = Color(0xFFFF9E64),
        comment = Color(0xFF565F89),
        function = Color(0xFF7AA2F7),
        tag = Color(0xFFF7768E),
        attribute = Color(0xFFE0AF68),
        operator = Color(0xFF89DDFF),
        annotation = Color(0xFFE0AF68)
    )

    val Dracula = EditorThemePalette(
        id = "dracula",
        name = "Dracula",
        isDark = true,
        background = Color(0xFF1E1F29),
        surface = Color(0xFF282A36),
        surfaceElevated = Color(0xFF343746),
        gutterBackground = Color(0xFF191A21),
        gutterText = Color(0xFF6272A4),
        activeLineBackground = Color(0xFF2C2F3E),
        activeLineNumber = Color(0xFFBD93F9),
        selectionBackground = Color(0x4444475A),
        searchMatchBackground = Color(0x66F1FA8C),
        borderColor = Color(0xFF3D4053),
        textPrimary = Color(0xFFF8F8F2),
        textSecondary = Color(0xFF8B93B8),
        accent = Color(0xFFBD93F9),
        keyword = Color(0xFFFF79C6),
        type = Color(0xFF8BE9FD),
        string = Color(0xFFF1FA8C),
        number = Color(0xFFBD93F9),
        comment = Color(0xFF6272A4),
        function = Color(0xFF50FA7B),
        tag = Color(0xFFFF79C6),
        attribute = Color(0xFF50FA7B),
        operator = Color(0xFFFF79C6),
        annotation = Color(0xFFFFB86C)
    )

    val MonokaiPro = EditorThemePalette(
        id = "monokai_pro",
        name = "Monokai Pro",
        isDark = true,
        background = Color(0xFF1E1D1F),
        surface = Color(0xFF272528),
        surfaceElevated = Color(0xFF343136),
        gutterBackground = Color(0xFF181719),
        gutterText = Color(0xFF5B595C),
        activeLineBackground = Color(0xFF2D2A2E),
        activeLineNumber = Color(0xFFFFD866),
        selectionBackground = Color(0x445B595C),
        searchMatchBackground = Color(0x66FFD866),
        borderColor = Color(0xFF3C393E),
        textPrimary = Color(0xFFFCFCFA),
        textSecondary = Color(0xFF939293),
        accent = Color(0xFFFFD866),
        keyword = Color(0xFFFF6188),
        type = Color(0xFF78DCE8),
        string = Color(0xFFFFD866),
        number = Color(0xFFAB9DF2),
        comment = Color(0xFF727072),
        function = Color(0xFFA9DC76),
        tag = Color(0xFFFF6188),
        attribute = Color(0xFF78DCE8),
        operator = Color(0xFFFF6188),
        annotation = Color(0xFFFC9867)
    )

    val Nord = EditorThemePalette(
        id = "nord",
        name = "Nord Arctic",
        isDark = true,
        background = Color(0xFF242933),
        surface = Color(0xFF2E3440),
        surfaceElevated = Color(0xFF3B4252),
        gutterBackground = Color(0xFF1F242D),
        gutterText = Color(0xFF616E88),
        activeLineBackground = Color(0xFF2F3542),
        activeLineNumber = Color(0xFF88C0D0),
        selectionBackground = Color(0x444C566A),
        searchMatchBackground = Color(0x66EBCB8B),
        borderColor = Color(0xFF3B4252),
        textPrimary = Color(0xFFECEFF4),
        textSecondary = Color(0xFFD8DEE9),
        accent = Color(0xFF88C0D0),
        keyword = Color(0xFF81A1C1),
        type = Color(0xFF8FBCBB),
        string = Color(0xFFA3BE8C),
        number = Color(0xFFB48EAD),
        comment = Color(0xFF616E88),
        function = Color(0xFF88C0D0),
        tag = Color(0xFF81A1C1),
        attribute = Color(0xFF8FBCBB),
        operator = Color(0xFF81A1C1),
        annotation = Color(0xFFD08770)
    )

    val GitHubLight = EditorThemePalette(
        id = "github_light",
        name = "GitHub Light",
        isDark = false,
        background = Color(0xFFFFFFFF),
        surface = Color(0xFFF6F8FA),
        surfaceElevated = Color(0xFFEDF1F5),
        gutterBackground = Color(0xFFF8FAFC),
        gutterText = Color(0xFF8C959F),
        activeLineBackground = Color(0xFFF1F5F9),
        activeLineNumber = Color(0xFF0969DA),
        selectionBackground = Color(0x330969DA),
        searchMatchBackground = Color(0x66F59E0B),
        borderColor = Color(0xFFD0D7DE),
        textPrimary = Color(0xFF1F2328),
        textSecondary = Color(0xFF57606A),
        accent = Color(0xFF0969DA),
        keyword = Color(0xFFCF222E),
        type = Color(0xFF953800),
        string = Color(0xFF0A3069),
        number = Color(0xFF0550AE),
        comment = Color(0xFF6E7781),
        function = Color(0xFF8250DF),
        tag = Color(0xFF116329),
        attribute = Color(0xFF0550AE),
        operator = Color(0xFFCF222E),
        annotation = Color(0xFF953800)
    )

    val allThemes: List<EditorThemePalette> = listOf(
        TokyoNight,
        Dracula,
        MonokaiPro,
        Nord,
        GitHubLight
    )

    fun byId(id: String): EditorThemePalette =
        allThemes.firstOrNull { it.id == id } ?: TokyoNight
}
