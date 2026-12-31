package io.github.artcraftandroid.procraft.canvas

import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryOpensOnTest {
    @Test
    fun aViewTheCurrentBrushIsNotInGivesWayToItsOwnSet() {
        // left on Favourites, the smudge tool's brush (set 3) not starred: opens on set 3,
        // where the brush shows highlighted, not on Favourites with nothing chosen
        assertEquals(3, libraryOpensOn(FAVORITES_SET, currentSet = 3, currentListed = false))
        // the same for Recent when the brush was never painted with
        assertEquals(3, libraryOpensOn(RECENT_SET, currentSet = 3, currentListed = false))
    }

    @Test
    fun aViewListingTheCurrentBrushStays() {
        // the painting brush is starred: Favourites opens again as it was left
        assertEquals(FAVORITES_SET, libraryOpensOn(FAVORITES_SET, currentSet = 3, currentListed = true))
        assertEquals(RECENT_SET, libraryOpensOn(RECENT_SET, currentSet = 3, currentListed = true))
    }

    @Test
    fun aSetLastShownGivesWayToTheCurrentBrushsOwn() {
        assertEquals(3, libraryOpensOn(0, currentSet = 3, currentListed = false))
        assertEquals(3, libraryOpensOn(3, currentSet = 3, currentListed = false))
    }

    @Test
    fun noBrushYetKeepsTheSetLastShown() {
        assertEquals(FAVORITES_SET, libraryOpensOn(FAVORITES_SET, currentSet = null, currentListed = false))
        assertEquals(2, libraryOpensOn(2, currentSet = null, currentListed = false))
    }
}
