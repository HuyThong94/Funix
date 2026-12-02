package vn.funix.fx22724.java.asm04.model;

import vn.funix.fx22724.java.asm04.common.CommonValid;
import vn.funix.fx22724.java.asm04.dao.AccountDao;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Customer extends User implements Serializable {
    private static final long serialVersionUID = 1L;
    // Danh sách tài khoản chỉ là bộ nhớ đệm, dữ liệu thật nằm trong accounts.dat
    private transient List<Account> accounts = new ArrayList<>();

    public Customer() {
        super();
    }

    public Customer(String name, String customerId) {
        super(name, customerId);
    }

    /**
     * Khởi tạo từ một dòng trong file text, thứ tự cột: customerId, name.
     */
    public Customer(List<String> values) {
        this(values.get(1).trim(), values.get(0).trim());
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
    }

    /**
     * Lấy các account của khách hàng này từ file (stream.filter theo customerId).
     * Mỗi lần gọi sẽ làm mới danh sách nên không bị trùng lặp.
     */
    public List<Account> getAccounts() {
        List<Account> result = new ArrayList<>();
        AccountDao.list().stream()
                .filter(account -> getCustomerId() != null && getCustomerId().equals(account.getCustomerId()))
                .forEach(result::add);
        accounts = result;
        return accounts;
    }

    public boolean isCustomerPremium() {
        // Khách hàng là premium nếu có ít nhất một tài khoản premium
        for (Account account : getAccounts()) {
            if (account.isAccountPremium()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Chỉ thêm khi số tài khoản chưa tồn tại trong hệ thống.
     *
     * @return true nếu tài khoản đã được lưu vào file thành công
     */
    public boolean addAccount(Account newAccount) {
        List<Account> accountList = AccountDao.list();
        for (Account account : accountList) {
            if (account.getAccountNumber().equals(newAccount.getAccountNumber())) {
                System.out.println("Tài khoản đã tồn tại!");
                return false;
            }
        }
        newAccount.setCustomerId(getCustomerId());
        accountList.add(newAccount);
        try {
            AccountDao.save(accountList);
            System.out.println("Tạo tài khoản thành công");
            return true;
        } catch (IOException e) {
            System.out.println("Không thể lưu tài khoản: " + e.getMessage());
            return false;
        }
    }

    public double getTotalAccountBalance() {
        double totalBalance = 0;
        for (Account account : getAccounts()) {
            totalBalance += account.getBalance();
        }
        return totalBalance;
    }

    private void displayHeader(List<Account> accountList) {
        boolean premium = false;
        double total = 0;
        for (Account account : accountList) {
            premium |= account.isAccountPremium();
            total += account.getBalance();
        }
        System.out.printf("%-12s | %20s | %7s | %20s%n", getCustomerId(), getName(),
                (premium ? "Premium" : "Normal"), String.format("%,.0f", total) + "đ");
    }

    public void displayInformation() {
        List<Account> accountList = getAccounts();
        displayHeader(accountList);
        int idx = 1;
        for (Account account : accountList) {
            System.out.printf("%-5s", idx);
            System.out.print(account);
            idx++;
        }
    }

    public Account getAccountByAccountNumber(List<Account> accounts, String accountNumber) {
        if (accounts == null || accountNumber == null) {
            return null;
        }
        for (Account account : accounts) {
            if (account.getAccountNumber().equals(accountNumber)) {
                return account;
            }
        }
        return null;
    }

    public void displayTransactionInformation() {
        List<Account> accountList = getAccounts();
        displayHeader(accountList);
        if (accountList.isEmpty()) {
            System.out.println("Khách hàng chưa có tài khoản nào, chưa có giao dịch.");
            return;
        }
        int idx = 1;
        for (Account account : accountList) {
            System.out.printf("%-5s", idx);
            System.out.print(account);
            idx++;
        }
        for (Account account : accountList) {
            System.out.println("Lịch sử giao dịch tài khoản " + account.getAccountNumber() + ":");
            account.displayTransactionsList();
        }
    }

    /**
     * Nhập số tiền, lặp lại cho tới khi số tiền thỏa điều kiện rút/chuyển của tài khoản
     * (bội số 10.000đ, hạn mức, số dư còn lại...).
     *
     * @return số tiền hợp lệ, hoặc null nếu người dùng gõ "exit" để hủy
     */
    private Double inputAmount(Scanner scanner, String prompt, SavingsAccount account) {
        while (true) {
            System.out.print(prompt + " (exit để hủy): ");
            String text = scanner.nextLine().trim();
            if (text.equalsIgnoreCase("exit")) {
                System.out.println("Đã hủy giao dịch.");
                return null;
            }
            if (!CommonValid.isValidMoneyTranfers(text) || Double.parseDouble(text) <= 0) {
                System.out.println("Số tiền không hợp lệ. Vui lòng nhập lại.");
            } else if (account.isAccepted(Double.parseDouble(text))) {
                return Double.parseDouble(text);
            }
        }
    }

    public void withdraw(Scanner scanner) {
        List<Account> accountList = getAccounts();
        if (accountList.isEmpty()) {
            System.out.println("Khách hàng không có tài khoản nào, thao tác không thành công");
            return;
        }
        Account account;
        do {
            System.out.print("Nhập số tài khoản: ");
            String stk = scanner.nextLine().trim();
            if (CommonValid.isValidAccountNumber(stk)) {
                account = getAccountByAccountNumber(accountList, stk);
                if (account == null) {
                    System.out.println("Tài khoản không tồn tại. Vui lòng nhập lại.");
                }
            } else {
                System.out.println("Số tài khoản không hợp lệ. Vui lòng nhập lại.");
                account = null;
            }
        } while (account == null);

        SavingsAccount savings = SavingsAccount.fromAccount(account);
        Double amount = inputAmount(scanner, "Nhập số tiền rút", savings);
        if (amount != null) {
            savings.withdraw(amount);
        }
    }

    public void transfer(Scanner scanner) {
        List<Account> myAccounts = getAccounts();
        if (myAccounts.isEmpty()) {
            System.out.println("Khách hàng không có tài khoản nào, thao tác không thành công");
            return;
        }
        // Tài khoản gửi phải thuộc khách hàng này
        Account accountSend;
        do {
            System.out.print("Nhập số tài khoản gửi: ");
            String stk = scanner.nextLine().trim();
            if (CommonValid.isValidAccountNumber(stk)) {
                accountSend = getAccountByAccountNumber(myAccounts, stk);
                if (accountSend == null) {
                    System.out.println("Tài khoản không tồn tại. Vui lòng nhập lại.");
                }
            } else {
                System.out.println("Số tài khoản không hợp lệ. Vui lòng nhập lại.");
                accountSend = null;
            }
        } while (accountSend == null);

        // Tài khoản nhận có thể thuộc bất kỳ khách hàng nào, nhưng không được trùng tài khoản gửi
        List<Account> allAccounts = AccountDao.list();
        Account accountReceive;
        do {
            System.out.print("Nhập số tài khoản nhận (exit để thoát): ");
            String receiveNumber = scanner.nextLine().trim();
            if (receiveNumber.equalsIgnoreCase("exit")) {
                System.out.println("Đã hủy chuyển tiền.");
                return;
            }
            accountReceive = null;
            if (!CommonValid.isValidAccountNumber(receiveNumber)) {
                System.out.println("Số tài khoản không hợp lệ. Vui lòng nhập lại.");
            } else if (receiveNumber.equals(accountSend.getAccountNumber())) {
                System.out.println("Tài khoản nhận không được trùng tài khoản gửi.");
            } else {
                accountReceive = getAccountByAccountNumber(allAccounts, receiveNumber);
                if (accountReceive == null) {
                    System.out.println("Tài khoản không tồn tại. Vui lòng nhập lại.");
                } else {
                    Customer receiver = accountReceive.getCustomer();
                    System.out.println("Gửi tiền đến tài khoản: " + receiveNumber
                            + (receiver != null ? " | " + receiver.getName() : ""));
                }
            }
        } while (accountReceive == null);

        // Kiểm tra điều kiện chuyển ngay khi nhập số tiền, trước bước xác nhận Y/N
        SavingsAccount sender = SavingsAccount.fromAccount(accountSend);
        Double amount = inputAmount(scanner, "Nhập số tiền chuyển", sender);
        if (amount == null) {
            return;
        }

        System.out.print("Xác nhận thực hiện chuyển " + String.format("%,.0f", amount)
                + "đ từ " + accountSend.getAccountNumber() + " đến " + accountReceive.getAccountNumber()
                + " (Y/N): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("Y")) {
            System.out.println("Đã hủy chuyển tiền.");
            return;
        }
        sender.transfer(SavingsAccount.fromAccount(accountReceive), amount);
    }
}
