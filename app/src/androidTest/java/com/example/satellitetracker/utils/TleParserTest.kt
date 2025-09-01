package com.example.satellitetracker.utils

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.satellitetracker.model.SatellitePosition
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TleParserTest {

    private lateinit var tleParser: TleParser

    // TLE d'entrée (valide pour l'ISS)
    private val tleName = "ISS (ZARYA)"
    private val line1 = "1 25544U 98067A   23001.00000000  .00001234  00000-0  28765-4 0  9990"
    private val line2 = "2 25544  51.6461 339.2971 0002842  89.9027 270.2598 15.50103472123456"

    @Before
    fun setup() {
        val context: Context = ApplicationProvider.getApplicationContext()
        tleParser = TleParser(context)
        tleParser.initializeOrekit()
    }

    @Test
    fun testValidTleParsing() {
        val tle = tleParser.parseTle(tleName, line1, line2)
        assertNotNull("TLE should be parsed correctly", tle)
        assertEquals("Satellite number should match", 25544, tle!!.satelliteNumber)
    }

    @Test
    fun testInvalidTleParsing() {
        val invalidLine1 = "1 00000U 00000A   INVALIDDATA"
        val invalidLine2 = "2 00000  00.0000 000.0000 0000000  00.0000 000.0000 00.00000000000000"

        val tle = tleParser.parseTle("INVALID", invalidLine1, invalidLine2)
        assertNull("Invalid TLE should not be parsed", tle)
    }

    @Test
    fun testCalculatePosition() {
        val tle = tleParser.parseTle(tleName, line1, line2)
        assertNotNull("TLE must not be null", tle)

        val position: SatellitePosition? = tleParser.calculateCurrentPosition(tle!!, tleName)

        assertNotNull("Position should not be null", position)
        assertEquals("Satellite name should match", tleName, position!!.satelliteName)
        assertTrue("Latitude should be in valid range", position.latitude in -90.0..90.0)
        assertTrue("Longitude should be in valid range", position.longitude in -180.0..180.0)
        assertTrue("Altitude should be positive", position.altitude > 0)
    }
}
