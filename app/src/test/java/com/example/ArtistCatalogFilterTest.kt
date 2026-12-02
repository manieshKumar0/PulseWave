package com.example

import com.example.data.remote.YouTubeMusicClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArtistCatalogFilterTest {

    @Test
    fun extractPrimaryArtistName_splitsCollaborationsAndFiltersPlaceholders() {
        assertEquals(
            "Daft Punk",
            YouTubeMusicClient.extractPrimaryArtistName("Daft Punk, Pharrell Williams")
        )
        assertEquals(
            "The Weeknd",
            YouTubeMusicClient.extractPrimaryArtistName("The Weeknd feat. Daft Punk")
        )
        assertEquals(
            "Simon & Garfunkel",
            YouTubeMusicClient.extractPrimaryArtistName("Simon & Garfunkel")
        )
        assertEquals(
            "",
            YouTubeMusicClient.extractPrimaryArtistName("Unknown Artist")
        )
        assertEquals(
            "",
            YouTubeMusicClient.extractPrimaryArtistName("Local Device")
        )
    }

    @Test
    fun isTrackByArtist_matchesExactAndCreditedCollabsStrictly() {
        assertTrue(YouTubeMusicClient.isTrackByArtist("The Weeknd", "The Weeknd"))
        assertTrue(YouTubeMusicClient.isTrackByArtist("the weeknd", "The Weeknd"))
        assertTrue(YouTubeMusicClient.isTrackByArtist("The Weeknd, Ariana Grande", "Ariana Grande"))
        assertTrue(YouTubeMusicClient.isTrackByArtist("Metro Boomin & Future", "Future"))
        assertTrue(YouTubeMusicClient.isTrackByArtist("Calvin Harris feat. Frank Ocean", "Frank Ocean"))

        assertFalse(YouTubeMusicClient.isTrackByArtist("Chris Brown", "Chris"))
        assertFalse(YouTubeMusicClient.isTrackByArtist("Tribute Band", "The Weeknd"))
        assertFalse(YouTubeMusicClient.isTrackByArtist("Karaoke Masters", "Adele"))
        assertFalse(YouTubeMusicClient.isTrackByArtist("Lofi Cover", "Taylor Swift"))
        assertFalse(YouTubeMusicClient.isTrackByArtist("Unknown Artist", "Daft Punk"))
    }
}
