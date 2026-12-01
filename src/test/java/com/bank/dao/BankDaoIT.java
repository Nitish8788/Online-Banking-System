package com.bank.dao;

import static org.junit.jupiter.api.Assertions.*;

import com.bank.model.*;
import com.bank.util.DBConnection;
import com.bank.util.PasswordUtil;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Database tests that run on an in-memory H2 database (MySQL mode), so no MySQL is needed.
 * They are not part of the normal build. Run them with:  mvn test -Dtest=BankDaoIT
 */
class BankDaoIT {
    private static final AtomicInteger COUNTER = new AtomicInteger();
    private final UserDAO users = new UserDAO();
    private final AccountDAO accounts = new AccountDAO();
    private final FdDAO fds = new FdDAO();
    private final LoanDAO loans = new LoanDAO();
    private final BeneficiaryDAO beneficiaries = new BeneficiaryDAO();

    @BeforeAll
    static void createSchema() throws Exception {
        String sql = new String(BankDaoIT.class.getResourceAsStream("/h2-schema.sql").readAllBytes(), StandardCharsets.UTF_8);
        try (Connection c = DBConnection.get(); Statement st = c.createStatement()) {
            for (String part : sql.split(";")) if (!part.isBlank()) st.execute(part);
        }
    }

    /** Registers a new user with Rs 1000 and returns their account. */
    private Account newCustomer() throws Exception {
        String email = "user" + COUNTER.incrementAndGet() + "@test.com";
        users.register("Test User", email, PasswordUtil.hash("secret1"));
        User u = users.login(email, "secret1");
        Account acc = accounts.findByUser(u.id());
        accounts.deposit(acc.id(), new BigDecimal("1000.00"));
        return accounts.findByUser(u.id());
    }

    private BigDecimal balanceOf(Account a) throws Exception {
        // look the account up again through its owner's holder name path: simplest is a fresh transfer-free read
        try (Connection c = DBConnection.get();
             var ps = c.prepareStatement("SELECT balance FROM accounts WHERE id=?")) {
            ps.setInt(1, a.id());
            var rs = ps.executeQuery();
            rs.next();
            return rs.getBigDecimal(1);
        }
    }

    @Test void registerLoginAndDuplicateEmail() throws Exception {
        users.register("Ann", "ann@test.com", PasswordUtil.hash("secret1"));
        assertNotNull(users.login("ann@test.com", "secret1"));
        assertNull(users.login("ann@test.com", "wrong"));
        assertNull(users.login("nobody@test.com", "secret1"));
        assertThrows(BankException.class, () -> users.register("Ann 2", "ann@test.com", PasswordUtil.hash("secret1")));
    }

    @Test void changePasswordNeedsCurrentPassword() throws Exception {
        users.register("Bob", "bob@test.com", PasswordUtil.hash("secret1"));
        User u = users.login("bob@test.com", "secret1");
        assertThrows(BankException.class, () -> users.changePassword(u.id(), "wrong", "newsecret"));
        users.changePassword(u.id(), "secret1", "newsecret");
        assertNull(users.login("bob@test.com", "secret1"));
        assertNotNull(users.login("bob@test.com", "newsecret"));
    }

    @Test void withdrawCannotGoBelowZero() throws Exception {
        Account a = newCustomer();
        accounts.withdraw(a.id(), new BigDecimal("200.00"));
        assertEquals(0, new BigDecimal("800.00").compareTo(balanceOf(a)));
        assertThrows(BankException.class, () -> accounts.withdraw(a.id(), new BigDecimal("5000.00")));
        assertEquals(0, new BigDecimal("800.00").compareTo(balanceOf(a)));
    }

    @Test void transferMovesMoneyBetweenAccounts() throws Exception {
        Account a = newCustomer(), b = newCustomer();
        accounts.transfer(a.id(), b.accountNo(), new BigDecimal("300.00"));
        assertEquals(0, new BigDecimal("700.00").compareTo(balanceOf(a)));
        assertEquals(0, new BigDecimal("1300.00").compareTo(balanceOf(b)));
    }

    @Test void transferRejectsBadReceiversAndLowBalance() throws Exception {
        Account a = newCustomer();
        assertThrows(BankException.class, () -> accounts.transfer(a.id(), "0000000000", BigDecimal.TEN));
        assertThrows(BankException.class, () -> accounts.transfer(a.id(), a.accountNo(), BigDecimal.TEN));
        Account b = newCustomer();
        assertThrows(BankException.class, () -> accounts.transfer(a.id(), b.accountNo(), new BigDecimal("99999.00")));
        assertEquals(0, new BigDecimal("1000.00").compareTo(balanceOf(a)));
    }

    @Test void historySummarySearchAndCount() throws Exception {
        Account a = newCustomer();                       // 1 deposit of 1000
        accounts.withdraw(a.id(), new BigDecimal("100.00"));
        assertEquals(2, accounts.count(a.id(), "", "", ""));
        assertEquals(1, accounts.count(a.id(), "WITHDRAW", "", ""));
        List<Txn> onlyDeposits = accounts.search(a.id(), "DEPOSIT", "", "", 10, 0);
        assertEquals(1, onlyDeposits.size());
        assertEquals(1, accounts.search(a.id(), "", "", "", 1, 0).size());   // paging
        BigDecimal[] sum = accounts.summary(a.id());
        assertEquals(0, new BigDecimal("1000.00").compareTo(sum[0]));
        assertEquals(0, new BigDecimal("100.00").compareTo(sum[1]));
    }

    @Test void holderNameLookup() throws Exception {
        Account a = newCustomer();
        assertEquals("Test User", accounts.holderName(a.accountNo()));
        assertNull(accounts.holderName("0000000000"));
    }

    @Test void fixedDepositLocksMoneyAndEarlyCloseReturnsPrincipal() throws Exception {
        Account a = newCustomer();
        fds.create(a.id(), new BigDecimal("400.00"), 12);
        assertEquals(0, new BigDecimal("600.00").compareTo(balanceOf(a)));
        List<FixedDeposit> list = fds.list(a.id());
        assertEquals(1, list.size());
        assertFalse(list.get(0).matured());
        assertThrows(BankException.class, () -> fds.create(a.id(), new BigDecimal("99999.00"), 12));
        fds.close(a.id(), list.get(0).id());
        assertEquals(0, new BigDecimal("1000.00").compareTo(balanceOf(a)));   // principal only
        assertThrows(BankException.class, () -> fds.close(a.id(), list.get(0).id()));   // already closed
    }

    @Test void loanApprovalCreditsMoneyOnlyOnce() throws Exception {
        Account a = newCustomer();
        loans.apply(a.id(), new BigDecimal("5000.00"), 12);
        List<AdminLoan> pending = loans.pending();
        AdminLoan mine = pending.stream().filter(l -> l.accountNo().equals(a.accountNo())).findFirst().orElseThrow();
        loans.decide(mine.id(), true);
        assertEquals(0, new BigDecimal("6000.00").compareTo(balanceOf(a)));
        assertThrows(BankException.class, () -> loans.decide(mine.id(), true));
        assertEquals("APPROVED", loans.list(a.id()).get(0).status());
    }

    @Test void rejectedLoanDoesNotCreditMoney() throws Exception {
        Account a = newCustomer();
        loans.apply(a.id(), new BigDecimal("5000.00"), 24);
        AdminLoan mine = loans.pending().stream().filter(l -> l.accountNo().equals(a.accountNo())).findFirst().orElseThrow();
        loans.decide(mine.id(), false);
        assertEquals(0, new BigDecimal("1000.00").compareTo(balanceOf(a)));
        assertEquals("REJECTED", loans.list(a.id()).get(0).status());
    }

    @Test void beneficiariesAddListDelete() throws Exception {
        Account a = newCustomer(), b = newCustomer();
        beneficiaries.add(a.id(), "Friend", b.accountNo());
        List<Beneficiary> list = beneficiaries.list(a.id());
        assertEquals(1, list.size());
        assertEquals("Test User", list.get(0).holderName());
        assertThrows(BankException.class, () -> beneficiaries.add(a.id(), "Again", b.accountNo()));
        assertThrows(BankException.class, () -> beneficiaries.add(a.id(), "Me", a.accountNo()));
        assertThrows(BankException.class, () -> beneficiaries.add(a.id(), "Ghost", "0000000000"));
        beneficiaries.delete(a.id(), list.get(0).id());
        assertTrue(beneficiaries.list(a.id()).isEmpty());
    }
}
