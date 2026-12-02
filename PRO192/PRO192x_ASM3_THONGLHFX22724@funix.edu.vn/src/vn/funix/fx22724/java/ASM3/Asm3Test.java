package vn.funix.fx22724.java.ASM3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vn.funix.fx22724.java.ASM3.models.Account;
import vn.funix.fx22724.java.ASM3.models.Bank;
import vn.funix.fx22724.java.ASM3.models.Customer;
import vn.funix.fx22724.java.ASM3.models.DigitalBank;
import vn.funix.fx22724.java.ASM3.models.DigitalCustomer;
import vn.funix.fx22724.java.ASM3.models.LoanAccount;
import vn.funix.fx22724.java.ASM3.models.SavingsAccount;
import vn.funix.fx22724.java.ASM3.models.User;

import static org.junit.jupiter.api.Assertions.*;

public class Asm3Test {
    private static final String ID_1 = "042094005195";
    private static final String ID_2 = "036193006291";

    private SavingsAccount savings;
    private LoanAccount loan;
    private DigitalBank bank;

    @BeforeEach
    void setUp() {
        savings = new SavingsAccount("123456", 1_000_000);      // thường (< 10 triệu)
        loan = new LoanAccount("654321", 5_000_000);            // thường (< 10 triệu), phí 5%
        bank = new DigitalBank();
        bank.addCustomer(ID_1, "Luong Huy Thong");
    }

    // ---------- SavingsAccount.isAccepted ----------
    @Test
    void savings_isAccepted_valid() {
        assertTrue(savings.isAccepted(500_000));
    }

    @Test
    void savings_isAccepted_notMultipleOf10000() {
        assertFalse(savings.isAccepted(55_000));
    }

    @Test
    void savings_isAccepted_belowMinimum() {
        assertFalse(savings.isAccepted(40_000));
    }

    @Test
    void savings_isAccepted_overLimitForNormalAccount() {
        assertFalse(new SavingsAccount("111111", 9_000_000).isAccepted(6_000_000));
    }

    @Test
    void savings_isAccepted_premiumHasNoLimit() {
        assertTrue(new SavingsAccount("111111", 20_000_000).isAccepted(6_000_000));
    }

    @Test
    void savings_isAccepted_remainingBalanceAtLeast50000() {
        SavingsAccount account = new SavingsAccount("111111", 100_000);
        assertFalse(account.isAccepted(60_000));   // còn 40.000
        assertTrue(account.isAccepted(50_000));    // còn đúng 50.000
    }

    // ---------- SavingsAccount.withdraw ----------
    @Test
    void savings_withdraw_success() {
        assertTrue(savings.withdraw(500_000));
        assertEquals(500_000, savings.getBalance());
        assertEquals(1, savings.getTransactions().size());
        assertTrue(savings.getTransactions().get(0).isStatus());
    }

    @Test
    void savings_withdraw_fail_keepsBalanceAndLogsFailedTransaction() {
        assertFalse(savings.withdraw(1_000_000));
        assertEquals(1_000_000, savings.getBalance());
        assertEquals(1, savings.getTransactions().size());
        assertFalse(savings.getTransactions().get(0).isStatus());
    }

    // ---------- LoanAccount ----------
    @Test
    void loan_getFee_normalAndPremium() {
        assertEquals(50_000, loan.getFee(1_000_000));                                      // 5%
        assertEquals(10_000, new LoanAccount("111111", 20_000_000).getFee(1_000_000));     // 1%
    }

    @Test
    void loan_isAccepted_valid() {
        assertTrue(loan.isAccepted(1_000_000));
    }

    @Test
    void loan_isAccepted_notMultipleOf10000() {
        assertFalse(loan.isAccepted(1_005_000));
    }

    @Test
    void loan_isAccepted_overMaxLimit() {
        assertFalse(new LoanAccount("111111").isAccepted(110_000_000));
    }

    @Test
    void loan_isAccepted_remainingLimitIncludingFeeMustBeAtLeast50000() {
        // hạn mức 5.000.000, rút 4.900.000 + phí 5% = 5.145.000 > hạn mức
        assertFalse(loan.isAccepted(4_900_000));
        // rút 4.500.000 + phí 225.000 = 4.725.000 -> còn 275.000
        assertTrue(loan.isAccepted(4_500_000));
    }

    @Test
    void loan_withdraw_success_deductsAmountAndFee() {
        assertTrue(loan.withdraw(2_000_000));
        assertEquals(5_000_000 - 2_000_000 - 100_000, loan.getBalance());
    }

    @Test
    void loan_withdraw_fail_keepsBalance() {
        assertFalse(loan.withdraw(5_000_000));
        assertEquals(5_000_000, loan.getBalance());
    }

    @Test
    void loan_newAccountHasMaxLimit() {
        assertEquals(LoanAccount.LOAN_ACCOUNT_MAX_BALANCE, new LoanAccount("222222").getBalance());
    }

    // ---------- validate ----------
    @Test
    void validateAccount() {
        assertTrue(Account.validateAccount("123456"));
        assertFalse(Account.validateAccount("12ab56"));
        assertFalse(Account.validateAccount("12345"));
        assertFalse(Account.validateAccount(null));
    }

    @Test
    void validateCustomerId() {
        assertTrue(User.validateCustomerId(ID_1));
        assertFalse(User.validateCustomerId("abc123"));
        assertFalse(User.validateCustomerId("04209400519"));
        assertFalse(User.validateCustomerId(null));
    }

    @Test
    void setCustomerId_invalid_throwsException() {
        Customer customer = new Customer();
        assertThrows(IllegalArgumentException.class, () -> customer.setCustomerId("123"));
        customer.setCustomerId(ID_1);
        assertEquals(ID_1, customer.getCustomerId());
    }

    // ---------- premium ----------
    @Test
    void isAccountPremium() {
        assertTrue(new SavingsAccount("111111", 10_000_000).isAccountPremium());
        assertFalse(new SavingsAccount("111111", 9_999_999).isAccountPremium());
    }

    @Test
    void isCustomerPremium_perCustomer_notShared() {
        DigitalCustomer a = new DigitalCustomer(ID_1, "A");
        DigitalCustomer b = new DigitalCustomer(ID_2, "B");
        a.addAccount(new SavingsAccount("111111", 11_000_000));
        b.addAccount(new SavingsAccount("222222", 1_000_000));
        assertTrue(a.isCustomerPremium());
        assertFalse(b.isCustomerPremium());
    }

    // ---------- bank / customer lookup ----------
    @Test
    void getCustomerById() {
        assertNotNull(bank.getCustomerById(ID_1));
        assertEquals("Luong Huy Thong", bank.getCustomerById(ID_1).getName());
        assertNull(bank.getCustomerById(ID_2));
    }

    @Test
    void isCustomerExisted() {
        assertTrue(bank.isCustomerExisted(ID_1));
        assertFalse(bank.isCustomerExisted(ID_2));
    }

    @Test
    void addCustomer_duplicateOrInvalid_isRejected() {
        assertFalse(bank.addCustomer(ID_1, "Trùng"));
        assertFalse(bank.addCustomer("123", "Sai CCCD"));
        assertEquals(1, bank.getCustomers().size());
    }

    @Test
    void bankAddCustomer_usesExistingSemantics() {
        Bank plain = new Bank();
        assertTrue(plain.addCustomer(new Customer("A", ID_1)));
        assertFalse(plain.addCustomer(new Customer("B", ID_1)));
        assertNull(plain.getCustomerById(ID_2));
    }

    @Test
    void isAccountExisted() {
        bank.getCustomerById(ID_1).addAccount(savings);
        assertTrue(bank.isAccountExisted("123456"));
        assertFalse(bank.isAccountExisted("999999"));
    }

    @Test
    void getTotalAccountBalance() {
        DigitalCustomer customer = bank.getCustomerById(ID_1);
        customer.addAccount(new SavingsAccount("111111", 1_000_000));
        customer.addAccount(new SavingsAccount("222222", 2_000_000));
        assertEquals(3_000_000, customer.getTotalAccountBalance());
    }

    @Test
    void addAccount_duplicateAccountNumber_isRejected() {
        DigitalCustomer customer = bank.getCustomerById(ID_1);
        assertTrue(customer.addAccount(new SavingsAccount("111111", 1_000_000)));
        assertFalse(customer.addAccount(new SavingsAccount("111111", 2_000_000)));
        assertEquals(1, customer.getAccounts().size());
    }

    @Test
    void getAccountByAccountNumber() {
        DigitalCustomer customer = bank.getCustomerById(ID_1);
        customer.addAccount(savings);
        assertSame(savings, customer.getAccountByAccountNumber("123456"));
        assertNull(customer.getAccountByAccountNumber("999999"));
    }

    // ---------- DigitalBank.withdraw ----------
    @Test
    void bankWithdraw_success() {
        bank.getCustomerById(ID_1).addAccount(savings);
        assertTrue(bank.withdraw(ID_1, "123456", 500_000));
        assertEquals(500_000, savings.getBalance());
    }

    @Test
    void bankWithdraw_unknownCustomerOrAccount_returnsFalse() {
        bank.getCustomerById(ID_1).addAccount(savings);
        assertFalse(bank.withdraw(ID_2, "123456", 500_000));
        assertFalse(bank.withdraw(ID_1, "999999", 500_000));
    }

    // ---------- constructor Account kiểm tra số tài khoản ----------
    @Test
    void accountConstructor_invalidNumber_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new SavingsAccount("12ab56", 1_000_000));
        assertThrows(IllegalArgumentException.class, () -> new LoanAccount("12345"));
        assertThrows(IllegalArgumentException.class, () -> new Account(null, 0, "SAVINGS"));
    }

    // ---------- Bank.addAccount chặn trùng số tài khoản giữa các khách hàng ----------
    @Test
    void bankAddAccount_duplicateAcrossCustomers_isRejected() {
        bank.addCustomer(ID_2, "Le Thi Huyen");
        assertTrue(bank.addAccount(ID_1, new SavingsAccount("111111", 1_000_000)));
        assertFalse(bank.addAccount(ID_2, new SavingsAccount("111111", 2_000_000)));
        assertTrue(bank.getCustomerById(ID_2).getAccounts().isEmpty());
        assertFalse(bank.addAccount("111111111111", new SavingsAccount("222222", 1_000_000))); // khách không tồn tại
    }

    // ---------- ngày giờ thống nhất ----------
    @Test
    void transactionTime_usesSameFormatAsReceipt() {
        savings.withdraw(100_000);
        String time = savings.getTransactions().get(0).getTime();
        assertTrue(time.matches("\\d{4}/\\d{2}/\\d{2} \\d{2}:\\d{2}:\\d{2}"));
        assertTrue(Account.getDateTime().matches("\\d{4}/\\d{2}/\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }
}
