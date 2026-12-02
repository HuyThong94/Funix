package vn.funix.fx22724.java.asm04.model;

import vn.funix.fx22724.java.asm04.dao.AccountDao;
import vn.funix.fx22724.java.asm04.service.IReport;
import vn.funix.fx22724.java.asm04.service.ITransfer;
import vn.funix.fx22724.java.asm04.service.Withdraw;

public class SavingsAccount extends Account implements Withdraw, IReport, ITransfer {
    private static final long serialVersionUID = 1L;
    private static final double MAX_WITHDRAW = 5000000;
    private static final double MIN_WITHDRAW = 50000;
    private static final double MIN_BALANCE = 50000;

    // Thời điểm của giao dịch vừa thực hiện, để biên lai và lịch sử giao dịch dùng cùng một mốc giờ
    private transient String receiptTime;

    public SavingsAccount() {
        super();
    }

    public SavingsAccount(String accountNumber, double balance) {
        super(accountNumber, balance, "SAVING");
    }

    /**
     * Chuyển một Account thường (đọc từ file) thành SavingsAccount để dùng được nghiệp vụ rút/chuyển tiền.
     */
    public static SavingsAccount fromAccount(Account account) {
        if (account instanceof SavingsAccount) {
            return (SavingsAccount) account;
        }
        SavingsAccount savings = new SavingsAccount(account.getAccountNumber(), account.getBalance());
        savings.setCustomerId(account.getCustomerId());
        return savings;
    }

    @Override
    public boolean withdraw(double amount) {
        if (!isAccepted(amount)) {
            System.out.println("Rút tiền thất bại!");
            return false;
        }
        receiptTime = getDateTime();
        setBalance(getBalance() - amount);
        AccountDao.update(this);
        createTransaction(-amount, receiptTime, true, "WITHDRAW");
        System.out.println("Rút tiền thành công!");
        log(amount, "WITHDRAW", null);
        return true;
    }

    @Override
    public boolean transfer(Account receiveAccount, double amount) {
        // Chặn trước khi trừ tiền: tài khoản nhận phải tồn tại và khác tài khoản gửi
        if (receiveAccount == null || getAccountNumber() == null
                || getAccountNumber().equals(receiveAccount.getAccountNumber())) {
            System.out.println("Tài khoản nhận không hợp lệ!");
            return false;
        }
        if (!isAccepted(amount)) {
            System.out.println("Chuyển tiền thất bại!");
            return false;
        }
        receiptTime = getDateTime();
        setBalance(getBalance() - amount);
        receiveAccount.setBalance(receiveAccount.getBalance() + amount);
        AccountDao.update(receiveAccount);
        AccountDao.update(this);
        createTransaction(-amount, receiptTime, true, "TRANSFER");
        receiveAccount.createTransaction(amount, receiptTime, true, "TRANSFER");
        System.out.println("Chuyển tiền thành công, biên lai giao dịch:");
        log(amount, "TRANSFER", receiveAccount);
        return true;
    }

    @Override
    public boolean isAccepted(double amount) {
        if (amount % 10000 != 0) {
            System.out.println("Số tiền phải là bội số của 10.000đ");
            return false;
        }
        if (amount < MIN_WITHDRAW) {
            System.out.println("Số tiền tối thiểu là " + String.format("%,.0f", MIN_WITHDRAW) + "đ");
            return false;
        }
        // Tài khoản thường bị giới hạn mỗi lần, tài khoản Premium thì không
        if (!isAccountPremium() && amount > MAX_WITHDRAW) {
            System.out.println("Số tiền tối đa mỗi lần là " + String.format("%,.0f", MAX_WITHDRAW) + "đ");
            return false;
        }
        // Số dư còn lại phải >= 50.000đ
        if (getBalance() - amount < MIN_BALANCE) {
            System.out.println("Số dư còn lại phải từ " + String.format("%,.0f", MIN_BALANCE) + "đ trở lên.");
            return false;
        }
        return true;
    }

    @Override
    public boolean isAccountPremium() {
        return this.getBalance() >= 10000000;
    }

    @Override
    public void log(double amount, String type, Account receiveAccount) {
        String time = receiptTime != null ? receiptTime : getDateTime();
        System.out.println("+----------+--------------------+----------+");
        System.out.printf("%30s%n", "BIÊN LAI GIAO DỊCH SAVINGS");
        System.out.printf("NGAY G/D: %28s%n", time);
        System.out.printf("ATM ID: %30s%n", "DIGITAL-BANK-ATM 2022");
        System.out.printf("SO TK: %31s%n", getAccountNumber());
        if ("WITHDRAW".equals(type)) {
            System.out.printf("SO TIEN RUT: %25s%n", String.format("%,.0f", amount) + "đ");
        } else if ("DEPOSIT".equals(type)) {
            System.out.printf("SO TIEN: %29s%n", String.format("%,.0f", amount) + "đ");
        } else {
            if (receiveAccount != null) {
                System.out.printf("SO TK NHAN: %26s%n", receiveAccount.getAccountNumber());
            }
            System.out.printf("SO TIEN CHUYEN: %22s%n", String.format("%,.0f", amount) + "đ");
        }
        System.out.printf("SO DU: %31s%n", String.format("%,.0f", getBalance()) + "đ");
        System.out.printf("PHI + VAT: %27s%n", String.format("%,.0f", 0.0) + "đ");
        System.out.println("+----------+--------------------+----------+");
    }
}
