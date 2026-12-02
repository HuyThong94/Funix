package vn.funix.fx22724.java.asm04;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import vn.funix.fx22724.java.asm04.common.CommonValid;
import vn.funix.fx22724.java.asm04.common.CustomerIdNotValidException;
import vn.funix.fx22724.java.asm04.dao.AccountDao;
import vn.funix.fx22724.java.asm04.dao.CustomerDao;
import vn.funix.fx22724.java.asm04.dao.TransactionDao;
import vn.funix.fx22724.java.asm04.model.*;
import vn.funix.fx22724.java.asm04.service.BinaryFileService;
import vn.funix.fx22724.java.asm04.service.TextFileService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho ASM4. Các file trong thư mục store/ được sao lưu trước mỗi test
 * và khôi phục sau test để không làm mất dữ liệu thật.
 */
public class Asm4Test {
    private static final String[] STORE_FILES = {
            "store/accounts.dat", "store/customers.dat", "store/transactions.dat"};

    private Path backupDir;
    private DigitalBank bank;

    @BeforeEach
    void setUp() throws IOException {
        backupDir = Files.createTempDirectory("asm4-backup");
        for (String file : STORE_FILES) {
            Path path = Path.of(file);
            if (Files.exists(path)) {
                Files.copy(path, backupDir.resolve(path.getFileName()), StandardCopyOption.REPLACE_EXISTING);
                Files.delete(path);
            }
        }
        bank = new DigitalBank();
    }

    @AfterEach
    void tearDown() throws IOException {
        for (String file : STORE_FILES) {
            Path path = Path.of(file);
            Files.deleteIfExists(path);
            Path backup = backupDir.resolve(path.getFileName());
            if (Files.exists(backup)) {
                Files.createDirectories(path.getParent());
                Files.copy(backup, path, StandardCopyOption.REPLACE_EXISTING);
                Files.delete(backup);
            }
        }
        Files.deleteIfExists(backupDir);
    }

    private static SavingsAccount savings(String number, double balance, String customerId) {
        SavingsAccount account = new SavingsAccount(number, balance);
        account.setCustomerId(customerId);
        return account;
    }

    private static Customer customer(String id, String name) {
        return new Customer(name, id);
    }

    // ---------- withdraw ----------
    @Test
    void withdraw_success_updatesBalanceFileAndTransaction() throws IOException {
        SavingsAccount account = savings("123456", 1_000_000, "012345678912");
        AccountDao.save(new ArrayList<>(List.of(account)));

        assertTrue(account.withdraw(500_000));

        assertEquals(500_000, account.getBalance());
        assertEquals(500_000, AccountDao.list().get(0).getBalance());
        List<Transaction> transactions = TransactionDao.list();
        assertEquals(1, transactions.size());
        assertEquals(-500_000, transactions.get(0).getAmount());
        assertEquals("WITHDRAW", transactions.get(0).getType());
    }

    @Test
    void withdraw_fail_keepsBalance() {
        SavingsAccount account = savings("123456", 1_000_000, "012345678912");
        assertFalse(account.withdraw(1_000_000)); // còn lại 0 < 50.000
        assertEquals(1_000_000, account.getBalance());
        assertTrue(TransactionDao.list().isEmpty());
    }

    // ---------- isAccepted ----------
    @Test
    void isAccepted_validAmount() {
        assertTrue(savings("111111", 1_000_000, "x").isAccepted(500_000));
    }

    @Test
    void isAccepted_notMultipleOf10000() {
        assertFalse(savings("111111", 1_000_000, "x").isAccepted(55_000));
    }

    @Test
    void isAccepted_belowMinimum() {
        assertFalse(savings("111111", 1_000_000, "x").isAccepted(40_000));
    }

    @Test
    void isAccepted_aboveLimitForNormalAccount() {
        assertFalse(savings("111111", 9_000_000, "x").isAccepted(6_000_000));
    }

    @Test
    void isAccepted_premiumHasNoMaxLimit() {
        assertTrue(savings("111111", 20_000_000, "x").isAccepted(6_000_000));
    }

    @Test
    void isAccepted_remainingBalanceMustBeAtLeast50000() {
        SavingsAccount account = savings("111111", 100_000, "x");
        assertFalse(account.isAccepted(60_000)); // còn 40.000
        assertTrue(account.isAccepted(50_000));  // còn đúng 50.000
    }

    // ---------- transfer ----------
    @Test
    void transfer_success_updatesBothAccountsAndCreatesTwoTransactions() throws IOException {
        SavingsAccount from = savings("111111", 2_000_000, "012345678912");
        SavingsAccount to = savings("222222", 1_000_000, "098765432109");
        AccountDao.save(new ArrayList<>(Arrays.asList(from, to)));

        assertTrue(from.transfer(to, 1_000_000));

        assertEquals(1_000_000, from.getBalance());
        assertEquals(2_000_000, to.getBalance());
        List<Account> stored = AccountDao.list();
        assertEquals(1_000_000, stored.stream().filter(a -> a.getAccountNumber().equals("111111")).findFirst().get().getBalance());
        assertEquals(2_000_000, stored.stream().filter(a -> a.getAccountNumber().equals("222222")).findFirst().get().getBalance());
        assertEquals(2, TransactionDao.list().size());
    }

    @Test
    void transfer_fail_whenBalanceNotEnough() {
        SavingsAccount from = savings("111111", 100_000, "012345678912");
        SavingsAccount to = savings("222222", 0, "098765432109");
        assertFalse(from.transfer(to, 100_000));
        assertEquals(100_000, from.getBalance());
        assertEquals(0, to.getBalance());
    }

    // ---------- validate ----------
    @Test
    void validateAccount() {
        assertTrue(CommonValid.validateAccount("123456"));
        assertFalse(CommonValid.validateAccount("12ab56"));
        assertFalse(CommonValid.validateAccount("12345"));
        assertFalse(CommonValid.validateAccount(null));
    }

    @Test
    void validateCustomerId() {
        assertTrue(CommonValid.isValidCustomerId("012345678912"));
        assertFalse(CommonValid.isValidCustomerId("abc123"));
        assertFalse(CommonValid.isValidCustomerId("01234567891"));
        assertThrows(CustomerIdNotValidException.class, () -> CommonValid.validateCustomerId("abc"));
    }

    @Test
    void setCustomerId_invalid_throwsException() {
        User user = new User();
        assertThrows(CustomerIdNotValidException.class, () -> user.setCustomerId("123"));
        user.setCustomerId("012345678912");
        assertEquals("012345678912", user.getCustomerId());
    }

    @Test
    void isValidMoney_doesNotCrashOnText() {
        assertFalse(CommonValid.isValidMoney("abc"));
        assertFalse(CommonValid.isValidMoney("49999"));
        assertFalse(CommonValid.isValidMoney("-60000"));
        assertTrue(CommonValid.isValidMoney("50000"));
    }

    // ---------- premium ----------
    @Test
    void isAccountPremium() {
        assertTrue(savings("111111", 10_000_000, "x").isAccountPremium());
        assertFalse(savings("111111", 9_999_999, "x").isAccountPremium());
    }

    @Test
    void isCustomerPremium_basedOnStoredAccounts() throws IOException {
        Customer premium = customer("012345678912", "A");
        Customer normal = customer("098765432109", "B");
        AccountDao.save(new ArrayList<>(Arrays.asList(
                savings("111111", 11_000_000, premium.getCustomerId()),
                savings("222222", 1_000_000, normal.getCustomerId()))));

        assertTrue(premium.isCustomerPremium());
        assertFalse(normal.isCustomerPremium());
    }

    // ---------- lookup ----------
    @Test
    void getCustomerById() {
        Customer a = customer("012345678912", "A");
        List<Customer> customers = List.of(a, customer("098765432109", "B"));
        assertSame(a, bank.getCustomerById(customers, "012345678912"));
        assertNull(bank.getCustomerById(customers, "111111111111"));
    }

    @Test
    void isCustomerExisted() {
        List<Customer> customers = List.of(customer("012345678912", "A"));
        assertTrue(DigitalBank.isCustomerExisted(customers, customer("012345678912", "Other")));
        assertFalse(DigitalBank.isCustomerExisted(customers, customer("111111111111", "C")));
    }

    @Test
    void isAccountExisted() {
        List<Account> accounts = List.of(savings("111111", 1, "x"));
        assertTrue(bank.isAccountExisted(accounts, savings("111111", 5, "y")));
        assertFalse(bank.isAccountExisted(accounts, savings("222222", 5, "y")));
    }

    @Test
    void getTotalAccountBalance() throws IOException {
        Customer c = customer("012345678912", "A");
        AccountDao.save(new ArrayList<>(Arrays.asList(
                savings("111111", 1_000_000, c.getCustomerId()),
                savings("222222", 2_000_000, c.getCustomerId()),
                savings("333333", 5_000_000, "098765432109"))));
        assertEquals(3_000_000, c.getTotalAccountBalance());
    }

    @Test
    void getAccounts_calledTwice_doesNotDuplicate() throws IOException {
        Customer c = customer("012345678912", "A");
        AccountDao.save(new ArrayList<>(List.of(savings("111111", 1_000_000, c.getCustomerId()))));
        c.getAccounts();
        assertEquals(1, c.getAccounts().size());
    }

    @Test
    void getAccountByAccountNumber() {
        Customer c = customer("012345678912", "A");
        Account acc = savings("111111", 5_000_000, c.getCustomerId());
        List<Account> accounts = List.of(acc);
        assertSame(acc, c.getAccountByAccountNumber(accounts, "111111"));
        assertNull(c.getAccountByAccountNumber(accounts, "999999"));
        assertNull(c.getAccountByAccountNumber(new ArrayList<>(), "111111"));
    }

    // ---------- đọc/ghi file ----------
    @Test
    void customerFromTextRow_mapsIdAndName() {
        Customer c = new Customer(Arrays.asList("042094005195", "Luong Huy Thong"));
        assertEquals("042094005195", c.getCustomerId());
        assertEquals("Luong Huy Thong", c.getName());
    }

    @Test
    void addCustomers_importsValidAndSkipsDuplicateOrInvalid() throws IOException {
        Path file = Files.createTempFile("customers", ".txt");
        Files.write(file, Arrays.asList(
                "042094005195,Luong Huy Thong",
                "042094005195,Trung ID",
                "123,ID sai",
                "036193006291,Le Thi Huyen"));
        try {
            bank.addCustomers(file.toString());
        } finally {
            Files.delete(file);
        }
        List<Customer> customers = CustomerDao.list();
        assertEquals(2, customers.size());
        assertEquals("Luong Huy Thong", customers.get(0).getName());
    }

    @Test
    void textFile_missingFile_returnsEmptyListWithoutThrowing() {
        assertTrue(TextFileService.readFile("khong_ton_tai.txt").isEmpty());
    }

    @Test
    void binaryFile_missingFile_returnsEmptyList() {
        assertTrue(BinaryFileService.<Account>readFile("store/khong_ton_tai.dat").isEmpty());
    }

    @Test
    void binaryFile_writeThenRead_roundTrip() throws IOException {
        List<Account> accounts = new ArrayList<>(Arrays.asList(
                savings("111111", 1_000_000, "012345678912"),
                savings("222222", 2_000_000, "012345678912")));
        AccountDao.save(accounts);
        List<Account> loaded = AccountDao.list();
        assertEquals(2, loaded.size());
        assertEquals("222222", loaded.get(1).getAccountNumber());
        assertEquals(2_000_000, loaded.get(1).getBalance());
    }

    @Test
    void binaryFile_writeToInvalidPath_throwsIOException() throws IOException {
        Path blocker = Files.createTempFile("blocker", ".tmp"); // là file nên không thể dùng làm thư mục
        try {
            assertThrows(IOException.class,
                    () -> BinaryFileService.writeFile(blocker.resolve("x.dat").toString(), new ArrayList<Account>()));
        } finally {
            Files.delete(blocker);
        }
    }

    @Test
    void accountDaoUpdate_replacesExistingAndAddsNew() throws IOException {
        AccountDao.save(new ArrayList<>(List.of(savings("111111", 1_000_000, "012345678912"))));
        AccountDao.update(savings("111111", 300_000, "012345678912"));
        AccountDao.update(savings("222222", 700_000, "012345678912"));

        List<Account> accounts = AccountDao.list();
        assertEquals(2, accounts.size());
        assertEquals(300_000, accounts.stream().filter(a -> a.getAccountNumber().equals("111111")).findFirst().get().getBalance());
    }

    // ---------- CustomerIdNotValidException trong constructor ----------
    @Test
    void userConstructor_invalidId_throwsCustomerIdNotValidException() {
        assertThrows(CustomerIdNotValidException.class, () -> new Customer("Ten", "abc"));
        assertThrows(CustomerIdNotValidException.class, () -> new Customer(Arrays.asList("123", "Ten")));
    }

    // ---------- transfer gọi trực tiếp ----------
    @Test
    void transfer_nullReceiver_returnsFalseWithoutDeducting() throws IOException {
        SavingsAccount from = savings("111111", 2_000_000, "012345678912");
        AccountDao.save(new ArrayList<>(List.of(from)));

        assertFalse(from.transfer(null, 500_000));

        assertEquals(2_000_000, from.getBalance());
        assertEquals(2_000_000, AccountDao.list().get(0).getBalance());
        assertTrue(TransactionDao.list().isEmpty());
    }

    @Test
    void transfer_sameAccountNumber_returnsFalseAndKeepsBalance() throws IOException {
        SavingsAccount from = savings("111111", 2_000_000, "012345678912");
        SavingsAccount same = savings("111111", 2_000_000, "012345678912");
        AccountDao.save(new ArrayList<>(List.of(from)));

        assertFalse(from.transfer(same, 500_000));

        assertEquals(2_000_000, from.getBalance());
        assertEquals(2_000_000, same.getBalance());
        assertEquals(2_000_000, AccountDao.list().get(0).getBalance());
        assertTrue(TransactionDao.list().isEmpty());
    }

    // ---------- addAccount trả kết quả để quyết định có ghi DEPOSIT hay không ----------
    @Test
    void addAccount_returnsTrueOnlyWhenSaved() {
        Customer c = customer("012345678912", "A");
        assertTrue(c.addAccount(new SavingsAccount("111111", 1_000_000)));
        assertFalse(c.addAccount(new SavingsAccount("111111", 2_000_000)));
        assertEquals(1, AccountDao.list().size());
        assertEquals("012345678912", AccountDao.list().get(0).getCustomerId());
    }

    // ---------- đọc file text ----------
    @Test
    void textFile_skipsBlankLinesAndTrimsValues() throws IOException {
        Path file = Files.createTempFile("customers", ".txt");
        Files.write(file, Arrays.asList("", " 042094005195 ,  Lương Huy Thông ", "   ", "036193006291,Le Thi Huyen"),
                java.nio.charset.StandardCharsets.UTF_8);
        try {
            List<List<String>> rows = TextFileService.readFile(file.toString());
            assertEquals(2, rows.size());
            assertEquals(List.of("042094005195", "Lương Huy Thông"), rows.get(0));
        } finally {
            Files.delete(file);
        }
    }

    @Test
    void addCustomers_skipsEmptyName() throws IOException {
        Path file = Files.createTempFile("customers", ".txt");
        Files.write(file, Arrays.asList("042094005195,   ", "036193006291", "042220007438,Luong Dang Minh"));
        try {
            bank.addCustomers(file.toString());
        } finally {
            Files.delete(file);
        }
        List<Customer> customers = CustomerDao.list();
        assertEquals(1, customers.size());
        assertEquals("042220007438", customers.get(0).getCustomerId());
    }

    // ---------- định dạng ngày giờ & Bank ----------
    @Test
    void getDateTime_usesSameFormatAsTransactionHistory() {
        assertTrue(Account.getDateTime().matches("\\d{4}/\\d{2}/\\d{2} \\d{2}:\\d{2}:\\d{2}"));
    }

    @Test
    void bank_setCustomers_assignsList() {
        Bank b = new Bank();
        List<Customer> customers = new ArrayList<>(List.of(customer("012345678912", "A")));
        b.setCustomers(customers);
        assertSame(customers, b.getCustomers());
    }
}
