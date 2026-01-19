package b_Money;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class CurrencyTest {
	Currency SEK, DKK, NOK, EUR;
	
	@Before
	public void setUp() throws Exception {
		/* Setup currencies with exchange rates */
		SEK = new Currency("SEK", 0.15);
		DKK = new Currency("DKK", 0.20);
		EUR = new Currency("EUR", 1.5);
	}

	@Test
	public void testGetName() {
		assertEquals("SEK", SEK.getName());
		assertEquals("DKK", DKK.getName());
		assertEquals("EUR", EUR.getName());
	}
	
	@Test
	public void testGetRate() {
		assertEquals(0.15, SEK.getRate(), 0.001);
		assertEquals(0.20, DKK.getRate(), 0.001);
		assertEquals(1.5, EUR.getRate(), 0.001);
	}
	
	@Test
	public void testSetRate() {
		SEK.setRate(0.25);
		assertEquals(0.25, SEK.getRate(), 0.001);
		SEK.setRate(0.15);
		assertEquals(0.15, SEK.getRate(), 0.001);
	}
	
	@Test
	public void testGlobalValue() {
		assertEquals(1500, (int)SEK.universalValue(10000));
		assertEquals(2000, (int)DKK.universalValue(10000));
		assertEquals(15000, (int)EUR.universalValue(10000));
	}
	
	@Test
	public void testValueInThisCurrency() {
		Integer sekAmount = 10000;
		Integer eurAmount = EUR.valueInThisCurrency(sekAmount, SEK);
		Integer expectedEur = (int)(SEK.universalValue(sekAmount) / EUR.getRate());
		assertEquals(expectedEur, eurAmount);
		
		Integer dkkAmount = 10000;
		Integer sekFromDkk = SEK.valueInThisCurrency(dkkAmount, DKK);
		Integer expectedSek = (int)(DKK.universalValue(dkkAmount) / SEK.getRate());
		assertEquals(expectedSek, sekFromDkk);
	}

}
