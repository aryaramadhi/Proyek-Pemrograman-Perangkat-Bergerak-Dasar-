package com.example.tplaboratoryandroid.feature.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeHeroSlidesTest {

    @Test
    fun heroSliderContainsExactlyFourDistinctStaticAssets() {
        assertEquals(4, HOME_HERO_SLIDES.size)
        assertEquals(4, HOME_HERO_SLIDES.distinct().size)
    }
}
