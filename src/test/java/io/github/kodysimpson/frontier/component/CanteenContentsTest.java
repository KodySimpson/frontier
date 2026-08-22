package io.github.kodysimpson.frontier.component;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CanteenContentsTest {
	@Test
	void emptyCanteensCanonicalizePurity() {
		CanteenContents contents = new CanteenContents(0, true);

		assertEquals(CanteenContents.EMPTY, contents);
		assertFalse(contents.purified());
	}

	@Test
	void nonEmptyCanteensPreservePurity() {
		CanteenContents untreated = new CanteenContents(2, false);
		CanteenContents purified = new CanteenContents(4, true);

		assertEquals(2, untreated.servings());
		assertFalse(untreated.purified());
		assertEquals(CanteenContents.MAX_SERVINGS, purified.servings());
		assertTrue(purified.purified());
	}

	@Test
	void servingsRejectValuesOutsideTheSerializedRange() {
		assertThrows(IllegalArgumentException.class, () -> new CanteenContents(-1, false));
		assertThrows(
				IllegalArgumentException.class,
				() -> new CanteenContents(CanteenContents.MAX_SERVINGS + 1, false)
		);
	}
}
