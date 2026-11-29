package dev.mstheesha.afk

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Inlined Material icons that would otherwise pull in `material-icons-extended`
 * (~35 MB / thousands of unused classes that severely slow down DEX merging and R8).
 */
object AppIcons {
    val Stop: ImageVector by lazy {
        vector("Stop", "M6,6h12v12H6z")
    }

    val ExpandMore: ImageVector by lazy {
        vector("ExpandMore", "M16.59,8.59L12,13.17 7.41,8.59 6,10l6,6 6,-6z")
    }

    val ExpandLess: ImageVector by lazy {
        vector("ExpandLess", "M12,8l-6,6 1.41,1.41L12,10.83l4.59,4.58L18,14z")
    }

    val Tune: ImageVector by lazy {
        vector(
            "Tune",
            "M3,17v2h6v-2H3z M3,5v2h10V5H3z M13,21v-2h8v-2h-8v-2h-2v6h2z " +
                "M7,9v2H3v2h4v2h2V9H7z M21,13v-2H11v2h10z M15,9h2V7h4V5h-4V3h-2v6z",
        )
    }

    val SignalCellularAlt: ImageVector by lazy {
        vector(
            "SignalCellularAlt",
            "M17,4h3v16h-3z M5,14h3v6H5z M11,9h3v11h-3z",
        )
    }

    val Schedule: ImageVector by lazy {
        vector(
            "Schedule",
            "M11.99,2C6.47,2 2,6.48 2,12s4.47,10 9.99,10C17.52,22 22,17.52 22,12S17.52,2 11.99,2z " +
                "M12,20c-4.42,0 -8,-3.58 -8,-8s3.58,-8 8,-8 8,3.58 8,8 -3.58,8 -8,8z " +
                "M12.5,7H11v6l5.25,3.15 0.75,-1.23 -4.5,-2.67z",
        )
    }

    val DataUsage: ImageVector by lazy {
        vector(
            "DataUsage",
            "M13,2.05v3.03c3.39,0.49 6,3.39 6,6.92 0,0.9 -0.18,1.75 -0.48,2.54l2.6,1.53" +
                "c0.56,-1.24 0.88,-2.62 0.88,-4.07 0,-5.18 -3.95,-9.45 -9,-9.95z " +
                "M12,19c-3.87,0 -7,-3.13 -7,-7 0,-3.53 2.61,-6.43 6,-6.92V2.05" +
                "c-5.06,0.5 -9,4.76 -9,9.95 0,5.52 4.47,10 9.99,10 3.31,0 6.24,-1.61 8.06,-4.09" +
                "l-2.6,-1.53C16.17,17.98 14.21,19 12,19z",
        )
    }

    val Restaurant: ImageVector by lazy {
        vector(
            "Restaurant",
            "M11,9H9V2H7v7H5V2H3v7c0,2.12 1.66,3.84 3.75,3.97V22h2.5v-9.03" +
                "C11.34,12.84 13,11.12 13,9V2h-2v7z M16,6v8h2.5v8H21V2c-2.76,0 -5,2.24 -5,4z",
        )
    }

    val ManageAccounts: ImageVector by lazy {
        vector(
            "ManageAccounts",
            "M10,4C7.79,4 6,5.79 6,8s1.79,4 4,4 4,-1.79 4,-4 -1.79,-4 -4,-4z " +
                "M10.67,13.02C10.45,13.01 10.23,13 10,13c-2.42,0 -4.68,0.67 -6.61,1.82" +
                "C2.51,15.34 2,16.32 2,17.35V20h9.26c-0.42,-0.85 -0.66,-1.81 -0.66,-2.82 " +
                "0,-1.56 0.56,-2.99 1.49,-4.1l-1.42,-0.06z " +
                "M20.75,16c0,-0.22 -0.03,-0.42 -0.06,-0.63l1.14,-1.01 -1,-1.73 -1.45,0.49" +
                "c-0.32,-0.27 -0.68,-0.48 -1.08,-0.63L18,11h-2l-0.3,1.49c-0.4,0.15 -0.76,0.36 -1.08,0.63" +
                "l-1.45,-0.49 -1,1.73 1.14,1.01c-0.03,0.21 -0.06,0.41 -0.06,0.63s0.03,0.42 0.06,0.63" +
                "l-1.14,1.01 1,1.73 1.45,-0.49c0.32,0.27 0.68,0.48 1.08,0.63L16,21h2l0.3,-1.49" +
                "c0.4,-0.15 0.76,-0.36 1.08,-0.63l1.45,0.49 1,-1.73 -1.14,-1.01" +
                "c0.03,-0.21 0.06,-0.41 0.06,-0.63z M17,18c-1.1,0 -2,-0.9 -2,-2s0.9,-2 2,-2 2,0.9 2,2 -0.9,2 -2,2z",
        )
    }

    val CleaningServices: ImageVector by lazy {
        vector(
            "CleaningServices",
            "M16,11h-1V3c0,-1.1 -0.9,-2 -2,-2h-2C9.9,1 9,1.9 9,3v8H8c-2.76,0 -5,2.24 -5,5v7h18v-7" +
                "C21,13.24 18.76,11 16,11z M19,21h-2v-3c0,-0.55 -0.45,-1 -1,-1s-1,0.45 -1,1v3h-2v-3" +
                "c0,-0.55 -0.45,-1 -1,-1s-1,0.45 -1,1v3H9v-3c0,-0.55 -0.45,-1 -1,-1s-1,0.45 -1,1v3H5v-5" +
                "c0,-1.65 1.35,-3 3,-3h8c1.65,0 3,1.35 3,3V21z",
        )
    }

    val ContentCopy: ImageVector by lazy {
        vector(
            "ContentCopy",
            "M16,1H4C2.9,1 2,1.9 2,3v14h2V3h12V1z M19,5H8C6.9,5 6,5.9 6,7v14c0,1.1 0.9,2 2,2h11" +
                "c1.1,0 2,-0.9 2,-2V7C21,5.9 20.1,5 19,5z M19,21H8V7h11V21z",
        )
    }

    private fun vector(name: String, pathData: String): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(
            pathData = PathParser().parsePathString(pathData).toNodes(),
            fill = SolidColor(Color.Black),
        ).build()
}
