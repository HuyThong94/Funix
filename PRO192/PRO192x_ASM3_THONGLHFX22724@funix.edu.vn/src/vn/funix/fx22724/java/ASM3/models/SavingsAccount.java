package vn.funix.fx22724.java.ASM3.models;

import vn.funix.fx22724.java.ASM3.Withdraw;
import vn.funix.fx22724.java.ASM3.service.ReportService;

public class SavingsAccount extends Account implements Withdraw, ReportService {
    public static final double SAVINGS_ACCOUNT_MAX_WITHDRAW = 5_000_000;
    private static final double MIN_WITHDRAW = 50_000;
    private static final double MIN_BALANCE = 50_000;

    public SavingsAccount(String accountNumber, double balance) {
        super(accountNumber, balance, "SAVINGS");
    }

    @Override
    public boolean withdraw(double amount) {
        if (!isAccepted(amount)) {
            logTransaction(amount, false);
            System.out.println("Rút tiền thất bại!");
            return false;
        }
        setBalance(getBalance() - amount);
        logTransaction(amount, true);
        System.out.println("Rút tiền thành công!");
        log(amount);
        return true;
    }

    /**
     * Điều kiện rút: bội số của 10.000đ, tối thiểu 50.000đ, tối đa 5.000.000đ mỗi lần
     * (tài khoản Premium không giới hạn) và số dư còn lại phải từ 50.000đ trở lên.
     */
    @Override
    public boolean isAccepted(double amount) {
        if (amount % 10_000 != 0) {
            System.out.println("Số tiền rút phải là bội số của 10.000đ");
            return false;
        }
        if (amount < MIN_WITHDRAW) {
            System.out.println("Số tiền rút tối thiểu là " + String.format("%,.0f", MIN_WITHDRAW) + "đ");
            return false;
        }
        if (!isAccountPremium() && amount > SAVINGS_ACCOUNT_MAX_WITHDRAW) {
            System.out.println("Số tiền rút tối đa mỗi lần là " + String.format("%,.0f", SAVINGS_ACCOUNT_MAX_WITHDRAW) + "đ");
            return false;
        }
        if (getBalance() - amount < MIN_BALANCE) {
            System.out.println("Số dư còn lại phải từ " + String.format("%,.0f", MIN_BALANCE) + "đ trở lên.");
            return false;
        }
        return true;
    }

    @Override
    public void log(double amount) {
        System.out.println("+----------+--------------------+----------+");
        System.out.printf("%30s%n", "BIÊN LAI GIAO DỊCH SAVINGS");
        System.out.printf("NGAY G/D: %28s%n", getReceiptTime());
        System.out.printf("ATM ID: %30s%n", "DIGITAL-BANK-ATM 2022");
        System.out.printf("SO TK: %31s%n", getAccountNumber());
        System.out.printf("SO TIEN: %29s%n", String.format("%,.0f", amount) + "đ");
        System.out.printf("SO DU: %31s%n", String.format("%,.0f", getBalance()) + "đ");
        System.out.printf("PHI + VAT: %27s%n", String.format("%,.0f", 0.0) + "đ");
        System.out.println("+----------+--------------------+----------+");
    }
}
