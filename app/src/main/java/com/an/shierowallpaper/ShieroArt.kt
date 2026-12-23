package com.an.shierowallpaper

import android.graphics.Color

data class TailSegment(val row: Int, val col: Int, val text: String)

object ShieroArt {

    val shieroCat = arrayOf(
        "        /\\                        /\\            ",
        "       /  \\                      /  \\           ",
        "      / /\\ \\                    / /\\ \\          ",
        "     / /::\\ \\    _..----.._    / /::\\ \\         ",
        "    | |::::\\ `--'  \\\\||//  '--` /::::| |        ",
        "    | |:::::\\     \\\\\\||///     /:::::| |        ",
        "   /   \\:::::`-..__\\\\||//__..-':::::/   \\       ",
        "  /  ~~ `-.          ||          .-' ~~  \\      ",
        " |  ~~~    \\                    /    ~~~  |     ",
        " | ~~~      |                  |      ~~~ |     ",
        " |  ~~    .-----.          .-----.    ~~  |     ",
        " |   ~   /       \\        /       \\   ~   |     ",
        " |      |         |      |         |      |     ",
        " |   ~   \\       /        \\       /   ~   |     ",
        " |  ~~    '-----'    /\\    '-----'    ~~  |     ",
        "  \\  ~~~            \\  /            ~~~  /      ",
        "---\\  ~~             \\/             ~~  /---    ",
        " ---\\   ~       \\    ||    /       ~   /---     ",
        "  ---\\           `--'  `--'           /---      ",
        "      `.            ~~~~            .'          ",
        "        `-.  `-.____________.-'  .-'            ",
        "          /  ~~  \\        /  ~~  \\              ",
        "         /  ~~~   `------'   ~~~  \\             ",
        "        |   ~~   |        |   ~~   |            ",
        "        |  ~~~   |   ||   |   ~~~  |            "
    )

    val minimalCat = arrayOf(
        "         /\\                      /\\             ",
        "        /  \\                    /  \\            ",
        "       /    \\                  /    \\           ",
        "      /  ::  \\   __________   /  ::  \\          ",
        "     |  ::::  `-'          '-`  ::::  |         ",
        "     |                                |         ",
        "    /                                  \\        ",
        "   /                                    \\       ",
        "  |                                      |      ",
        "  |                                      |      ",
        "  |       .-----.          .-----.       |      ",
        "  |      /       \\        /       \\      |      ",
        "  |     |         |      |         |     |      ",
        "  |      \\       /        \\       /      |      ",
        "  |       '-----'    /\\    '-----'       |      ",
        "   \\                 \\/                 /       ",
        " ---\\                                  /---     ",
        "  ---\\             \\ || /             /---      ",
        "      \\             `--'             /          ",
        "       `.                          .'           ",
        "         `-.____________________.-'             ",
        "           |                    |               ",
        "           |                    |               ",
        "           |       |    |       |               ",
        "           |_______|    |_______|               "
    )

    val shibaDog = arrayOf(
        "        /\\                        /\\            ",
        "       /  \\                      /  \\           ",
        "      / /\\ \\                    / /\\ \\          ",
        "     / /::\\ \\   _..------.._   / /::\\ \\         ",
        "    | |::::\\ `-'            '-` /::::| |        ",
        "    | |:::::\\                  /:::::| |        ",
        "   /   \\:::::`-..__________..-':::::/   \\       ",
        "  /    .-'                        '-.    \\      ",
        " |    /      ..              ..      \\    |     ",
        " |   |      (__)            (__)      |   |     ",
        " |   |    .-----.          .-----.    |   |     ",
        " |   |   /       \\        /       \\   |   |     ",
        " |   |  |         |      |         |  |   |     ",
        " |    \\  \\       /        \\       /  /    |     ",
        "  \\    \\  '-----'   .--.   '-----'  /    /      ",
        "   \\    \\          (####)          /    /       ",
        "    \\    `-.        `--'        .-'    /        ",
        "     \\      \\     \\  ||  /     /      /         ",
        "      \\      `-.   `-''-'   .-'      /          ",
        "       `.       `-.______.-'       .'           ",
        "         `-.  `-.__________.--' .-'             ",
        "           /    (  ~~~~~~  )    \\               ",
        "          /      \\        /      \\              ",
        "         |        |      |        |             ",
        "         |        |  ||  |        |             "
    )

    val sleepyFox = arrayOf(
        "      /\\                            /\\          ",
        "     /  \\                          /  \\         ",
        "    / /\\ \\                        / /\\ \\        ",
        "   / /::\\ \\     _..------.._     / /::\\ \\       ",
        "  / /::::\\ \\ .-'    \\\\//    '-. / /::::\\ \\      ",
        " | |::::::\\`'       \\\\//       '`/::::::| |     ",
        "  \\ \\::::::\\                    /::::::/ /      ",
        "   \\ `-.::::`                  '::::.-' /       ",
        "    \\   `-.                      .-'   /        ",
        "   /  ~~   \\                    /   ~~  \\       ",
        "  /  ~~~  .-----.          .-----.  ~~~  \\      ",
        " |  ~~~~ /       \\        /       \\ ~~~~  |     ",
        "  \\  ~~ |         |      |         | ~~  /      ",
        "   \\  ~  \\       /        \\       /  ~  /       ",
        "    \\     '-----'          '-----'     /        ",
        "     `.             .--.             .'         ",
        "       `.          (####)          .'           ",
        "         `-.        `--'        .-'             ",
        "            `-.    \\ || /    .-'                ",
        "               `-.  `--'  .-'                   ",
        "              /   `------'   \\                  ",
        "             /  ~~~      ~~~  \\                 ",
        "            |   ~~~      ~~~   |                ",
        "            |    ~~  ||  ~~    |                ",
        "            |________||________|                "
    )

    val loafArt = arrayOf(
        "             _..----.._                     ",
        "        /\\.-'  \\\\||//  '-.  /\\              ",
        "       /  \\    \\\\\\||///   \\/  \\             ",
        "      | :: \\_..__||__..__/ :: |             ",
        "     /  ~~                   ~~ \\           ",
        "    |  ~~~   ___      ___   ~~~  |          ",
        "    |  ~~   `---' /\\ `---'   ~~  |          ",
        "   --\\  ~        \\  /        ~  /--         ",
        "    --\\   ~   \\   \\/   /   ~   /--          ",
        "      .`-._    `--'`--'    _.-'.            ",
        "     /  ~~~`-.__________. -'~~~  \\   .~.    ",
        "    |   ~~~~    ~~~~~~    ~~~~    | / ~ )   ",
        "    |  ~~~~~   ~~~~~~~~   ~~~~~   || ~ /    ",
        "    |   ~~~~  (  )  (  )  ~~~~    |_/ ~/    ",
        "     \\________(__)__(__)_________/____/     "
    )

    val peekerArt = arrayOf(
        "        /\\                        /\\            ",
        "       /  \\                      /  \\           ",
        "      / /\\ \\                    / /\\ \\          ",
        "     / /::\\ \\    _..----.._    / /::\\ \\         ",
        "    | |::::\\ `--'  \\\\||//  '--` /::::| |        ",
        "    | |:::::\\     \\\\\\||///     /:::::| |        ",
        "   /   \\:::::`-..__\\\\||//__..-':::::/   \\       ",
        "  /  ~~ `-.          ||          .-' ~~  \\      ",
        " |  ~~~    \\                    /    ~~~  |     ",
        " | ~~~      |                  |      ~~~ |     ",
        " |  ~~    .-----.          .-----.    ~~  |     ",
        " |   ~   /       \\        /       \\   ~   |     ",
        " |      |         |      |         |      |     ",
        " |   ~   \\       /        \\       /   ~   |     ",
        " |  ~~    '-----'    /\\    '-----'    ~~  |     "
    )

    val tailSegments = listOf(
        TailSegment(19, 42, "  .~."),
        TailSegment(20, 41, " / ~ )"),
        TailSegment(21, 40, "| ~ /"),
        TailSegment(22, 38, "_/ ~/"),
        TailSegment(23, 36, "\\___/")
    )

    fun getMainArt(companion: String): Array<String> = when (companion) {
        "minimal" -> minimalCat
        "shiba" -> shibaDog
        "fox" -> sleepyFox
        else -> shieroCat
    }

    fun getCharColor(
        ch: Char,
        row: Int,
        col: Int,
        palette: ShieroPalette,
        coatPattern: String,
        companion: String = "shiero"
    ): Int {
        if (ch == ':') return palette.earInner
        if (ch == '#') return palette.nose
        if (row in 14..16 && col in 19..24 && (ch == '/' || ch == '\\')) return palette.nose
        if (row in 16..18 && (col <= 4 || col >= 41) && ch == '-') return palette.whisker
        if (row in 10..14 && (col in 9..19 || col in 26..36) && ch in ".-'/\\|") return palette.eyeRing

        // Shiba & Fox accent snout / cheek highlights
        if (companion == "shiba" && row in 15..22 && col in 13..31 && ch in "()~_-") {
            return if (palette.isLight) palette.stripe else Color.parseColor("#EFE9E1")
        }
        if (companion == "fox" && row in 11..19 && (col in 4..10 || col in 34..42) && ch == '~') {
            return if (palette.isLight) palette.stripe else Color.parseColor("#EFE9E1")
        }

        val isStripeChar = ch == '~' || (row in 4..7 && col in 17..29 && ch in "|/\\")
        return when (coatPattern) {
            "void" -> {
                if (palette.isLight) {
                    if (isStripeChar) Color.parseColor("#3B3F4A") else Color.parseColor("#1D2028")
                } else {
                    if (isStripeChar) Color.parseColor("#2A2E38") else Color.parseColor("#474E5E")
                }
            }
            "tuxedo" -> {
                if (row >= 17 && col in 14..32) Color.parseColor("#EAECEF")
                else if (isStripeChar) Color.parseColor("#2D323D")
                else Color.parseColor("#545B6B")
            }
            "calico" -> {
                when {
                    row in 0..8 && col < 20 -> Color.parseColor("#D88C51")
                    row in 4..15 && col > 30 -> Color.parseColor("#555B66")
                    isStripeChar -> Color.parseColor("#C97D47")
                    else -> if (palette.isLight) Color.parseColor("#4A423A") else Color.parseColor("#EAE2D6")
                }
            }
            else -> if (isStripeChar) palette.stripe else palette.fur
        }
    }

    fun getAccessoryOverlays(accessory: String): List<Triple<Float, Float, String>> = when (accessory) {
        "headphones" -> listOf(
            Triple(2f, 11f, ".-------------------------."),
            Triple(3f, 8f, ".-'"),
            Triple(3f, 36f, "'-. "),
            Triple(7f, 0f, "||"),
            Triple(8f, 0f, "||"),
            Triple(9f, 0f, "||"),
            Triple(7f, 43f, "||"),
            Triple(8f, 43f, "||"),
            Triple(9f, 43f, "||")
        )
        "glasses" -> listOf(
            Triple(10f, 8f, "+---------+"),
            Triple(10f, 25f, "+---------+"),
            Triple(11f, 8f, "|"),
            Triple(11f, 18f, "|======|"),
            Triple(11f, 35f, "|"),
            Triple(12f, 8f, "|"),
            Triple(12f, 18f, "|"),
            Triple(12f, 25f, "|"),
            Triple(12f, 35f, "|"),
            Triple(14f, 8f, "+---------+"),
            Triple(14f, 25f, "+---------+")
        )
        "beanie" -> listOf(
            Triple(0f, 19f, "(###)"),
            Triple(1f, 15f, ".-----------."),
            Triple(2f, 13f, "/#############\\"),
            Triple(3f, 12f, "|===============|")
        )
        "crown" -> listOf(
            Triple(0f, 16f, "/\\   /\\   /\\"),
            Triple(1f, 16f, "\\ \\_/  \\_/ /"),
            Triple(2f, 16f, "|==*====*==|")
        )
        "wizard" -> listOf(
            Triple(-2f, 21f, "/\\"),
            Triple(-1f, 19f, "/  \\"),
            Triple(0f, 17f, "/  * \\"),
            Triple(1f, 15f, "/______\\"),
            Triple(2f, 11f, "==================")
        )
        else -> emptyList()
    }
}
