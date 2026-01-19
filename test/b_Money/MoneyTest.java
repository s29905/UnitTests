package b_Money;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class MoneyTest {
	Currency SEK, DKK, NOK, EUR;
	Money SEK100, EUR10, SEK200, EUR20, SEK0, EUR0, SEKn100;
	
	@Before
	public void setUp() throws Exception {
		SEK = new Currency("SEK", 0.15);
		DKK = new Currency("DKK", 0.20);
		EUR = new Currency("EUR", 1.5);
		SEK100 = new Money(10000, SEK);
		EUR10 = new Money(1000, EUR);
		SEK200 = new Money(20000, SEK);
		EUR20 = new Money(2000, EUR);
		SEK0 = new Money(0, SEK);
		EUR0 = new Money(0, EUR);
		SEKn100 = new Money(-10000, SEK);
	}

	@Test
	public void testGetAmount() {
		assertEquals(10000, (int)SEK100.getAmount());
		assertEquals(1000, (int)EUR10.getAmount());
		assertEquals(0, (int)SEK0.getAmount());
		assertEquals(-10000, (int)SEKn100.getAmount());
	}

	@Test
	public void testGetCurrency() {
		assertSame(SEK, SEK100.getCurrency());
		assertSame(EUR, EUR10.getCurrency());
		assertSame(SEK, SEK0.getCurrency());
	}

	@Test
	public void testToString() {
		assertEquals("100.00 SEK", SEK100.toString());
		assertEquals("10.00 EUR", EUR10.toString());
		assertEquals("0.00 SEK", SEK0.toString());
		assertEquals("-100.00 SEK", SEKn100.toString());
	}

	@Test
	public void testGlobalValue() {
		assertEquals(1500, (int)SEK100.universalValue());
		assertEquals(15000, (int)EUR10.universalValue());
		assertEquals(0, (int)SEK0.universalValue());
	}

	@Test
	public void testEqualsMoney() {
		Money eurEquivalent = new Money(1000, EUR);
		assertTrue(SEK100.equals(eurEquivalent));
		assertTrue(SEK100.equals(SEK100));
		assertFalse(SEK100.equals(SEK200));
		assertFalse(SEK100.equals(null));
	}

	@Test
	public void testAdd() {
		Money result1 = SEK100.add(SEK100);
		assertEquals(20000, (int)result1.getAmount());
		assertSame(SEK, result1.getCurrency());
		
		Money result2 = SEK100.add(EUR10);
		assertTrue(result2.getAmount() > 0);
		assertSame(SEK, result2.getCurrency());
	}

	@Test
	public void testSub() {
		Money result1 = SEK200.sub(SEK100);
		assertEquals(10000, (int)result1.getAmount());
		assertSame(SEK, result1.getCurrency());
		
		Money result2 = SEK100.sub(EUR10);
		assertTrue(result2.getAmount() < SEK100.getAmount());
		assertSame(SEK, result2.getCurrency());
	}

	@Test
	public void testIsZero() {
		assertTrue(SEK0.isZero());
		assertTrue(EUR0.isZero());
		assertFalse(SEK100.isZero());
		assertFalse(SEKn100.isZero());
	}

	@Test
	public void testNegate() {
		Money negated = SEK100.negate();
		assertEquals(-10000, (int)negated.getAmount());
		assertSame(SEK, negated.getCurrency());
		
		Money negatedNegative = SEKn100.negate();
		assertEquals(10000, (int)negatedNegative.getAmount());
		assertSame(SEK, negatedNegative.getCurrency());
	}

	@Test
	public void testCompareTo() {
		assertTrue(SEK100.compareTo(SEK200) < 0);
		assertTrue(SEK200.compareTo(SEK100) > 0);
		assertEquals(0, SEK100.compareTo(new Money(1000, EUR)));
		assertTrue(SEK0.compareTo(SEK100) < 0);
	}
}
