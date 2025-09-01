package com.example.satellitetracker.utils

import android.content.Context
import com.example.satellitetracker.model.SatellitePosition
import org.orekit.bodies.OneAxisEllipsoid
import org.orekit.data.DataContext
import org.orekit.data.DataProvidersManager
import org.orekit.data.DirectoryCrawler
import org.orekit.frames.FramesFactory
import org.orekit.propagation.analytical.tle.TLE
import org.orekit.propagation.analytical.tle.TLEPropagator
import org.orekit.time.AbsoluteDate
import org.orekit.time.TimeScalesFactory
import org.orekit.utils.Constants
import org.orekit.utils.IERSConventions
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class TleParser(private val context: Context) {

    private var isOrekitInitialized = false

    private fun copyAssetFolder(assetFolderPath: String, destFolder: File) {
        val assetManager = context.assets
        val files = assetManager.list(assetFolderPath) ?: return

        if (!destFolder.exists()) {
            destFolder.mkdirs()
        }

        for (filename in files) {
            val assetPath = if (assetFolderPath.isEmpty()) filename else "$assetFolderPath/$filename"
            val outFile = File(destFolder, filename)

            if (assetManager.list(assetPath)?.isNotEmpty() == true) {
                copyAssetFolder(assetPath, outFile)
            } else {
                assetManager.open(assetPath).use { input ->
                    outFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }
        }
    }

    fun initializeOrekit() {
        if (!isOrekitInitialized) {
            try {
                // Copie complète des données Orekit (tous les sous-dossiers)
                val orekitDataFolder = File(context.filesDir, "orekit-data")
                copyAssetFolder("orekit-data", orekitDataFolder)

                // Ajouter le dossier à Orekit via DataContext
                DataContext.getDefault().dataProvidersManager.addProvider(
                    DirectoryCrawler(orekitDataFolder)
                )

                isOrekitInitialized = true
            } catch (e: Exception) {
                throw RuntimeException("Erreur d'initialisation Orekit: ${e.message}", e)
            }
        }
    }

    fun parseTle(satelliteName: String, line1: String, line2: String): TLE? {
        return try {
            initializeOrekit()
            TLE(line1, line2)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun calculateCurrentPosition(tle: TLE, satelliteName: String): SatellitePosition? {
        return try {
            initializeOrekit()

            val propagator = TLEPropagator.selectExtrapolator(tle)
            val currentDate = AbsoluteDate(Date(), TimeScalesFactory.getUTC())

            val earthFrame = FramesFactory.getITRF(IERSConventions.IERS_2010, true)
            val pv = propagator.getPVCoordinates(currentDate, earthFrame)

            val earth = OneAxisEllipsoid(
                Constants.WGS84_EARTH_EQUATORIAL_RADIUS,
                Constants.WGS84_EARTH_FLATTENING,
                earthFrame
            )

            val point = earth.transform(pv.position, earthFrame, currentDate)

            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

            SatellitePosition(
                satelliteName = satelliteName,
                latitude = Math.toDegrees(point.latitude),
                longitude = Math.toDegrees(point.longitude),
                altitude = point.altitude / 1000.0,
                timestamp = dateFormat.format(currentDate.toDate(TimeScalesFactory.getUTC()))
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun isValidTleFormat(line1: String, line2: String): Boolean {
        return try {
            line1.length == 69 &&
                    line2.length == 69 &&
                    line1.startsWith("1 ") &&
                    line2.startsWith("2 ")
        } catch (e: Exception) {
            false
        }
    }
}
