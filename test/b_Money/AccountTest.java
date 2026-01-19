package b_Money;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class AccountTest {
	Currency SEK, DKK;
	Bank Nordea;
	Bank DanskeBank;
	Bank SweBank;
	Account testAccount;
	
	@Before
	public void setUp() throws Exception {
		SEK = new Currency("SEK", 0.15);
		SweBank = new Bank("SweBank", SEK);
		SweBank.openAccount("Alice");
		testAccount = new Account("Hans", SEK);
		testAccount.deposit(new Money(10000000, SEK));

		SweBank.deposit("Alice", new Money(1000000, SEK));
	}
	
	@Test
	public void testAddRemoveTimedPayment() {
		assertFalse(testAccount.timedPaymentExists("payment1"));
		testAccount.addTimedPayment("payment1", 5, 2, new Money(10000, SEK), SweBank, "Alice");
		assertTrue(testAccount.timedPaymentExists("payment1"));
		
		testAccount.removeTimedPayment("payment1");
		assertFalse(testAccount.timedPaymentExists("payment1"));
	}
	
	@Test
	public void testTimedPayment() throws AccountDoesNotExistException {
		Money paymentAmount = new Money(50000, SEK);
		int initialBalance = testAccount.getBalance().getAmount();
		int aliceInitialBalance = SweBank.getBalance("Alice");
		
		testAccount.addTimedPayment("payment1", 3, 2, paymentAmount, SweBank, "Alice");
		
		testAccount.tick();
		assertEquals(initialBalance, (int)testAccount.getBalance().getAmount());
		assertEquals(aliceInitialBalance, (int)SweBank.getBalance("Alice"));
		
		testAccount.tick();
		assertEquals(initialBalance - paymentAmount.getAmount(), (int)testAccount.getBalance().getAmount());
		assertEquals(aliceInitialBalance + paymentAmount.getAmount(), (int)SweBank.getBalance("Alice"));
		
		int balanceAfterFirst = testAccount.getBalance().getAmount();
		testAccount.tick();
		testAccount.tick();
		testAccount.tick();
		assertEquals(balanceAfterFirst - paymentAmount.getAmount(), (int)testAccount.getBalance().getAmount());
	}

	@Test
	public void testAddWithdraw() {
		Money depositAmount = new Money(50000, SEK);
		int initialBalance = testAccount.getBalance().getAmount();
		
		testAccount.deposit(depositAmount);
		assertEquals(initialBalance + depositAmount.getAmount(), (int)testAccount.getBalance().getAmount());
		
		Money withdrawAmount = new Money(20000, SEK);
		int balanceAfterDeposit = testAccount.getBalance().getAmount();
		testAccount.withdraw(withdrawAmount);
		assertEquals(balanceAfterDeposit - withdrawAmount.getAmount(), (int)testAccount.getBalance().getAmount());
	}
	
	@Test
	public void testGetBalance() {
		Money balance = testAccount.getBalance();
		assertNotNull(balance);
		assertEquals(10000000, (int)balance.getAmount());
		assertSame(SEK, balance.getCurrency());
		
		Money depositAmount = new Money(25000, SEK);
		testAccount.deposit(depositAmount);
		Money newBalance = testAccount.getBalance();
		assertEquals(10025000, (int)newBalance.getAmount());
	}
}
