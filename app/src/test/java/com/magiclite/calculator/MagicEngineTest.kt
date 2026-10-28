package com.magiclite.calculator

import com.magiclite.calculator.core.logic.MagicEngine
import com.magiclite.calculator.core.logic.strategies.MagicExecutionContext
import com.magiclite.calculator.core.logic.strategies.MagicRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MagicEngineTest {

    private lateinit var magicEngine: MagicEngine
    private lateinit var registry: MagicRegistry

    @Before
    fun setUp() {
        registry = MagicRegistry.getInstance()
        magicEngine = MagicEngine(registry)
    }

    @Test
    fun testOnlyLiteStrategiesRegistered() {
        val strategies = registry.getAllStrategies()
        assertEquals(3, strategies.size)
        assertNotNull(registry.getStrategy("DIGIT_FLIP"))
        assertNotNull(registry.getStrategy("LUCKY"))
        assertNotNull(registry.getStrategy("PHONE_NUMBER_FORCE"))
        assertNull(registry.getStrategy("GHOST_TYPING"))
    }

    @Test
    fun testDigitFlipIdentification() {
        assertEquals(
            MagicEngine.TrickType.DIGIT_FLIP,
            magicEngine.identifyTrick("66", customTrigger = "66")
        )
        assertEquals(
            MagicEngine.TrickType.DIGIT_FLIP,
            magicEngine.identifyTrick("1234", customTrigger = "1234")
        )
    }

    @Test
    fun testLuckyIdentification() {
        assertEquals(MagicEngine.TrickType.LUCKY, magicEngine.identifyTrick("7"))
        assertEquals(MagicEngine.TrickType.LUCKY, magicEngine.identifyTrick("77"))
        assertEquals(MagicEngine.TrickType.LUCKY, magicEngine.identifyTrick("777"))
    }

    @Test
    fun testPhoneNumberIdentification() {
        assertEquals(
            MagicEngine.TrickType.PHONE_NUMBER_FORCE,
            magicEngine.identifyTrick("9876543210")
        )
        assertEquals(MagicEngine.TrickType.NONE, magicEngine.identifyTrick("987654321"))
        assertEquals(MagicEngine.TrickType.NONE, magicEngine.identifyTrick("12345abcde"))
    }

    @Test
    fun testDigitFlipExecution() {
        val result = magicEngine.performMagic(
            input = "66",
            type = MagicEngine.TrickType.DIGIT_FLIP,
            flipResult = "999"
        )
        assertEquals("999", result.displayValue)
    }

    @Test
    fun testLuckyExecution() {
        val result = magicEngine.performMagic(
            input = "12345",
            type = MagicEngine.TrickType.LUCKY,
            forcedLucky = "777"
        )
        assertEquals("777", result.displayValue)
    }

    @Test
    fun testPhoneNumberForceExecution() {
        val result = magicEngine.performMagic(
            input = "9876543210",
            type = MagicEngine.TrickType.PHONE_NUMBER_FORCE,
            forcedPhone = "9998887776"
        )
        assertEquals("9998887776", result.displayValue)
    }

    @Test
    fun testNoneTypeReturnsInputUnchanged() {
        val result = magicEngine.performMagic(input = "42", type = MagicEngine.TrickType.NONE)
        assertEquals("42", result.displayValue)
        assertEquals("No Trick", result.trickName)
    }

    @Test
    fun testRegistryExecutionContextDirect() {
        val context = MagicExecutionContext(forcedLuckyNumber = "123")
        val result = registry.executeTrick("LUCKY", "7", context)
        assertNotNull(result)
        assertEquals("123", result?.displayValue)
        assertTrue(result?.trickType == MagicEngine.TrickType.LUCKY)
    }

}
