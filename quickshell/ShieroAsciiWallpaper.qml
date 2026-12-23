import QtQuick

// Lean Quickshell QML Canvas component for Veyra dotfiles (Hyprland + matugen)
// Bind surfaceColor, accentColor, furColor, and irisColor to your ThemeService tokens.
Item {
    id: root
    anchors.fill: parent

    property color surfaceColor: "#101216"
    property color accentColor: "#a6c4b5"
    property color furColor: "#c4b6a6"
    property color stripeColor: "#7d6d5d"
    property color irisColor: "#d8a85c"
    property color noseColor: "#d48c8c"
    property int fpsCap: 30

    property real pointerX: width * 0.5
    property real pointerY: height * 0.5
    property real lookX: 0
    property real lookY: 0
    property real petTimer: 0
    property real timeSec: 0

    readonly property var catArt: [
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
    ]

    Timer {
        interval: Math.max(16, Math.round(1000 / root.fpsCap))
        running: root.visible
        repeat: true
        onTriggered: {
            var dt = interval / 1000.0
            root.timeSec += dt
            if (root.petTimer > 0) root.petTimer = Math.max(0, root.petTimer - dt)
            var dx = root.pointerX - root.width * 0.5
            var dy = root.pointerY - root.height * 0.5
            var dist = Math.hypot(dx, dy)
            var norm = Math.min(1.0, dist / Math.max(80, Math.min(root.width, root.height) * 0.4))
            var ang = Math.atan2(dy, dx)
            root.lookX += (Math.cos(ang) * norm - root.lookX) * Math.min(1, dt * 10)
            root.lookY += (Math.sin(ang) * norm - root.lookY) * Math.min(1, dt * 10)
            canvas.requestPaint()
        }
    }

    MouseArea {
        anchors.fill: parent
        hoverEnabled: true
        onPositionChanged: function(mouse) {
            root.pointerX = mouse.x
            root.pointerY = mouse.y
        }
        onClicked: root.petTimer = 2.4
    }

    Canvas {
        id: canvas
        anchors.fill: parent
        onPaint: {
            var ctx = getContext("2d")
            ctx.fillStyle = root.surfaceColor
            ctx.fillRect(0, 0, width, height)

            var cols = root.catArt[0].length
            var rows = root.catArt.length
            var fontSize = Math.max(10, Math.min(20, Math.floor(Math.min((width * 0.8) / (cols * 0.62), (height * 0.7) / (rows * 1.18)))))
            ctx.font = fontSize + "px monospace"
            var cellW = ctx.measureText("M").width
            var cellH = Math.round(fontSize * 1.18)
            var originX = Math.round((width - cols * cellW) * 0.5)
            var originY = Math.round((height - rows * cellH) * 0.5 + cellH + Math.sin(root.timeSec * 1.7) * 2.5)

            for (var r = 0; r < rows; r++) {
                var line = root.catArt[r]
                for (var c = 0; c < line.length; c++) {
                    var ch = line[c]
                    if (ch === " ") continue
                    ctx.fillStyle = (ch === "~") ? root.stripeColor : (ch === ":" ? root.noseColor : root.furColor)
                    ctx.fillText(ch, originX + c * cellW, originY + r * cellH)
                }
            }

            var eyes = [13, 30]
            for (var i = 0; i < eyes.length; i++) {
                var cx = eyes[i]
                var px = originX + (cx + root.lookX * 1.9) * cellW
                var py = originY + (12 + root.lookY * 0.7) * cellH
                if (root.petTimer > 0) {
                    ctx.fillStyle = root.irisColor
                    ctx.fillText(" .---. ", originX + (cx - 3) * cellW, originY + 12 * cellH)
                } else {
                    ctx.fillStyle = root.irisColor
                    ctx.fillText("▓▓▓", px - cellW, py - cellH * 0.35)
                    ctx.fillText("▓▓▓", px - cellW, py + cellH * 0.45)
                    ctx.fillStyle = root.surfaceColor
                    ctx.fillText("█", px, py - cellH * 0.35)
                    ctx.fillText("█", px, py + cellH * 0.45)
                }
            }
        }
    }
}
