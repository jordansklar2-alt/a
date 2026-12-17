package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.os.data.AuraPreferencesRepository
import com.example.os.model.AuraAccent
import com.example.os.model.LiveTileFlipCadence
import com.example.os.model.StartTile
import com.example.os.model.SystemAppId
import com.example.os.model.TileColorStyle
import com.example.os.model.TileSize
import com.example.os.ui.packMetroTiles
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `tile size cycles through all four Windows 10 Mobile sizes`() {
    assertEquals(TileSize.MEDIUM, TileSize.SMALL.next())
    assertEquals(TileSize.WIDE, TileSize.MEDIUM.next())
    assertEquals(TileSize.LARGE, TileSize.WIDE.next())
    assertEquals(TileSize.SMALL, TileSize.LARGE.next())
  }

  @Test
  fun `packMetroTiles places mixed sizes without overlap in 4 and 6 column grids`() {
    val tiles = listOf(
      StartTile("t1", "Calendar", TileSize.LARGE, appId = SystemAppId.CALENDAR),
      StartTile("t2", "Weather", TileSize.WIDE, appId = SystemAppId.WEATHER),
      StartTile("t3", "Phone", TileSize.SMALL, appId = SystemAppId.PHONE),
      StartTile("t4", "Mail", TileSize.MEDIUM, appId = SystemAppId.MAIL),
      StartTile("t5", "Photos", TileSize.SMALL, appId = SystemAppId.PHOTOS)
    )

    for (cols in listOf(4, 6)) {
      val (placed, totalRows) = packMetroTiles(tiles, cols)
      assertEquals(tiles.size, placed.size)
      assertTrue(totalRows >= 4)

      val seenCells = mutableSetOf<Pair<Int, Int>>()
      placed.forEach { p ->
        assertTrue("Tile exceeds column bounds", p.col + p.colSpan <= cols)
        for (r in p.row until p.row + p.rowSpan) {
          for (c in p.col until p.col + p.colSpan) {
            assertTrue("Overlap detected at ($r, $c)", seenCells.add(r to c))
          }
        }
      }
    }
  }

  @Test
  fun `preferences repository persists tile customization and live flip settings`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = AuraPreferencesRepository(context)

    val customTiles = listOf(
      StartTile(
        id = "custom_1",
        title = "Weather",
        size = TileSize.LARGE,
        appId = SystemAppId.WEATHER,
        customHexColor = AuraAccent.CRIMSON.hex,
        liveFlipEnabled = false
      )
    )
    repo.saveStartTiles(customTiles)
    repo.updateAccent(AuraAccent.CORAL)
    repo.updateTileColorStyle(TileColorStyle.BRAND_MIX)
    repo.updateLiveTileAnimations(false)
    repo.updateFlipCadence(LiveTileFlipCadence.BRISK)

    val savedTiles = repo.startTilesFlow.first()
    val savedSettings = repo.settingsFlow.first()

    assertEquals(1, savedTiles.size)
    assertEquals(TileSize.LARGE, savedTiles.first().size)
    assertEquals(AuraAccent.CRIMSON.hex, savedTiles.first().customHexColor)
    assertFalse(savedTiles.first().liveFlipEnabled)

    assertEquals(AuraAccent.CORAL, savedSettings.accent)
    assertEquals(TileColorStyle.BRAND_MIX, savedSettings.tileColorStyle)
    assertFalse(savedSettings.liveTileAnimationsEnabled)
    assertEquals(LiveTileFlipCadence.BRISK, savedSettings.flipCadence)
  }

  @Test
  fun `default start tiles showcase all four sizes and pack cleanly`() {
    val defaults = AuraPreferencesRepository.defaultStartTiles()
    val sizes = defaults.map { it.size }.toSet()
    assertTrue(sizes.containsAll(TileSize.entries))
    val (placed, _) = packMetroTiles(defaults, 6)
    assertEquals(defaults.size, placed.size)
  }
}
