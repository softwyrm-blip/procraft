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
    fun favouritesChosenAsThePageIsReturnedToForAStarredBrush() {
        // Favourites was the user's page, the smudge tool's unstarred brush (set 3) opened on its
        // own set, and now a tool whose brush (set 5) is starred opens: back to Favourites, not
        // to the starred brush's own set 5
        assertEquals(
            FAVORITES_SET,
            libraryOpensOn(3, currentSet = 5, currentListed = false, favoritesPreferred = true, currentFavorite = true),
        )
        // still on Favourites itself, a starred brush stays there as before
        assertEquals(
            FAVORITES_SET,
            libraryOpensOn(FAVORITES_SET, currentSet = 5, currentListed = true, favoritesPreferred = true, currentFavorite = true),
        )
    }

    @Test
    fun favouritesChosenAsThePageStillGivesWayForAnUnstarredBrush() {
        // the preference stands, but an unstarred brush opens on its own set where it is listed
        assertEquals(
            3,
            libraryOpensOn(FAVORITES_SET, currentSet = 3, currentListed = false, favoritesPreferred = true, currentFavorite = false),
        )
        assertEquals(
            3,
            libraryOpensOn(7, currentSet = 3, currentListed = false, favoritesPreferred = true, currentFavorite = false),
        )
    }

    @Test
    fun withoutThePreferenceAStarredBrushOpensOnItsOwnSet() {
        // the user last tapped a set of the library themselves: no return to Favourites
        assertEquals(
            5,
            libraryOpensOn(3, currentSet = 5, currentListed = false, favoritesPreferred = false, currentFavorite = true),
        )
        // Recent last shown and listing the brush still stays, starred or not
        assertEquals(
            RECENT_SET,
            libraryOpensOn(RECENT_SET, currentSet = 5, currentListed = true, favoritesPreferred = false, currentFavorite = true),
        )
    }

    @Test
    fun noBrushYetKeepsTheSetLastShown() {
        assertEquals(FAVORITES_SET, libraryOpensOn(FAVORITES_SET, currentSet = null, currentListed = false))
        assertEquals(2, libraryOpensOn(2, currentSet = null, currentListed = false))
    }
}
