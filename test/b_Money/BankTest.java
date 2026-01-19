package b_Money;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

public class BankTest {
	Currency SEK, DKK;
	Bank SweBank, Nordea, DanskeBank;
	
	@Before
	public void setUp() throws Exception {
		DKK = new Currency("DKK", 0.20);
		SEK = new Currency("SEK", 0.15);
		SweBank = new Bank("SweBank", SEK);
		Nordea = new Bank("Nordea", SEK);
		DanskeBank = new Bank("DanskeBank", DKK);
		SweBank.openAccount("Ulrika");
		SweBank.openAccount("Bob");
		Nordea.openAccount("Bob");
		DanskeBank.openAccount("Gertrud");
	}

	@Test
	public void testGetName() {
		assertEquals("SweBank", SweBank.getName());
		assertEquals("Nordea", Nordea.getName());
		assertEquals("DanskeBank", DanskeBank.getName());
	}

	@Test
	public void testGetCurrency() {
		assertSame(SEK, SweBank.getCurrency());
		assertSame(SEK, Nordea.getCurrency());
		assertSame(DKK, DanskeBank.getCurrency());
	}

	@Test
	public void testOpenAccount() throws AccountExistsException, AccountDoesNotExistException {
		SweBank.openAccount("Alice");
		assertNotNull(SweBank.getBalance("Alice"));
		assertEquals(0, (int)SweBank.getBalance("Alice"));
		
		try {
			SweBank.openAccount("Ulrika");
			fail("Should throw AccountExistsException");
		} catch (AccountExistsException e) {
		}
	}

	@Test
	public void testDeposit() throws AccountDoesNotExistException {
		Money depositAmount = new Money(50000, SEK);
		SweBank.deposit("Ulrika", depositAmount);
		assertEquals(50000, (int)SweBank.getBalance("Ulrika"));
		
		SweBank.deposit("Ulrika", depositAmount);
		assertEquals(100000, (int)SweBank.getBalance("Ulrika"));
		
		try {
			SweBank.deposit("NonExistent", depositAmount);
			fail("Should throw AccountDoesNotExistException");
		} catch (AccountDoesNotExistException e) {
		}
	}

	@Test
	public void testWithdraw() throws AccountDoesNotExistException {
		Money depositAmount = new Money(100000, SEK);
		Money withdrawAmount = new Money(30000, SEK);
		SweBank.deposit("Bob", depositAmount);
		
		SweBank.withdraw("Bob", withdrawAmount);
		assertEquals(70000, (int)SweBank.getBalance("Bob"));
		
		try {
			SweBank.withdraw("NonExistent", withdrawAmount);
			fail("Should throw AccountDoesNotExistException");
		} catch (AccountDoesNotExistException e) {
		}
	}
	
	@Test
	public void testGetBalance() throws AccountDoesNotExistException {
		assertEquals(0, (int)SweBank.getBalance("Ulrika"));
		
		Money depositAmount = new Money(75000, SEK);
		SweBank.deposit("Bob", depositAmount);
		assertEquals(75000, (int)SweBank.getBalance("Bob"));
		
		try {
			SweBank.getBalance("NonExistent");
			fail("Should throw AccountDoesNotExistException");
		} catch (AccountDoesNotExistException e) {
		}
	}
	
	@Test
	public void testTransfer() throws AccountDoesNotExistException {
		Money initialAmount = new Money(100000, SEK);
		Money transferAmount = new Money(25000, SEK);
		SweBank.deposit("Ulrika", initialAmount);
		
		SweBank.transfer("Ulrika", "Bob", transferAmount);
		assertEquals(75000, (int)SweBank.getBalance("Ulrika"));
		assertEquals(25000, (int)SweBank.getBalance("Bob"));
		
		SweBank.transfer("Ulrika", Nordea, "Bob", transferAmount);
		assertEquals(50000, (int)SweBank.getBalance("Ulrika"));
		assertEquals(50000, (int)Nordea.getBalance("Bob"));
		
		try {
			SweBank.transfer("NonExistent", "Bob", transferAmount);
			fail("Should throw AccountDoesNotExistException");
		} catch (AccountDoesNotExistException e) {
		}
	}
	
	@Test
	public void testTimedPayment() throws AccountDoesNotExistException {
		Money initialAmount = new Money(100000, SEK);
		Money paymentAmount = new Money(10000, SEK);
		SweBank.deposit("Ulrika", initialAmount);
		
		SweBank.addTimedPayment("Ulrika", "payment1", 2, 1, paymentAmount, SweBank, "Bob");
		
		SweBank.tick();
		assertEquals(100000, (int)SweBank.getBalance("Ulrika"));
		assertEquals(0, (int)SweBank.getBalance("Bob"));
		
		SweBank.tick();
		assertEquals(90000, (int)SweBank.getBalance("Ulrika"));
		assertEquals(10000, (int)SweBank.getBalance("Bob"));
		
		SweBank.removeTimedPayment("Ulrika", "payment1");
		int balanceBefore = SweBank.getBalance("Ulrika");
		SweBank.tick();
		assertEquals(balanceBefore, (int)SweBank.getBalance("Ulrika"));
	}
}
