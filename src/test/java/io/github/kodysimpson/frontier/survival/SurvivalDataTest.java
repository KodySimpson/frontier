package io.github.kodysimpson.frontier.survival;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SurvivalDataTest {
	@Test
	void clampHandlesBoundsAndOverflowSafeLongInputs() {
		assertEquals(SurvivalData.MIN_STAT, SurvivalData.clamp(Long.MIN_VALUE));
		assertEquals(SurvivalData.MIN_STAT, SurvivalData.clamp(-1));
		assertEquals(0, SurvivalData.clamp(0));
		assertEquals(10, SurvivalData.clamp(10));
		assertEquals(SurvivalData.MAX_STAT, SurvivalData.clamp(20));
		assertEquals(SurvivalData.MAX_STAT, SurvivalData.clamp(21));
		assertEquals(SurvivalData.MAX_STAT, SurvivalData.clamp(Long.MAX_VALUE));
	}
}
