package com.example

import com.example.os.data.AuraPreferencesRepository
import com.example.os.model.StartTile
import com.example.os.model.SystemAppId
import com.example.os.model.TileSize
import com.example.os.ui.packMetroTiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun tile_size_cycles_through_all_four_sizes() {
    assertEquals(TileSize.MEDIUM, TileSize.SMALL.next())
    assertEquals(TileSize.WIDE, TileSize.MEDIUM.next())
    assertEquals(TileSize.LARGE, TileSize.WIDE.next())
    assertEquals(TileSize.SMALL, TileSize.LARGE.next())
  }

  @Test
  fun packMetroTiles_places_mixed_sizes_without_overlap() {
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
  fun default_start_tiles_showcase_all_four_sizes_and_pack_cleanly() {
    val defaults = AuraPreferencesRepository.defaultStartTiles()
    val sizes = defaults.map { it.size }.toSet()
    assertTrue(sizes.containsAll(TileSize.entries))
    val (placed, _) = packMetroTiles(defaults, 6)
    assertEquals(defaults.size, placed.size)
  }
}
