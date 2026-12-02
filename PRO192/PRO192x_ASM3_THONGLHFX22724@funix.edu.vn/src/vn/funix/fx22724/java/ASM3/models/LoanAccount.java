package vn.funix.fx22724.java.ASM3.models;

import vn.funix.fx22724.java.ASM3.Withdraw;
import vn.funix.fx22724.java.ASM3.service.ReportService;

public class LoanAccount extends Account implements Withdraw, ReportService {
    public static final double LOAN_ACCOUNT_MAX_BALANCE = 100_000_000;
    public static final double LOAN_ACCOUNT_WITHDRAW_FEE = 0.05;
    public static final double LOAN_ACCOUNT_WITHDRAW_PREMIUM_FEE = 0.01;
    private static final double MIN_WITHDRAW = 50_000;
    private static final double MIN_REMAINING_LIMIT = 50_000;

    /**
     * Tài khoản tín dụng mới có hạn mức tối đa 100.000.000đ.
     */
    public LoanAccount(String accountNumber) {
        this(accountNumber, LOAN_ACCOUNT_MAX_BALANCE);
    }

    public LoanAccount(String accountNumber, double balance) {
        super(accountNumber, balance, "LOAN");
    }

    /**
     * Phí giao dịch: 0.05 trên số tiền cho tài khoản thường, 0.01 cho tài khoản Premium.
     */
    public double getFee(double amount) {
        return amount * (isAccountPremium() ? LOAN_ACCOUNT_WITHDRAW_PREMIUM_FEE : LOAN_ACCOUNT_WITHDRAW_FEE);
    }

    @Override
    public boolean withdraw(double amount) {
        if (!isAccepted(amount)) {
            logTransaction(amount, false);
            System.out.println("Rút tiền thất bại!");
            return false;
        }
        double fee = getFee(amount);
        setBalance(getBalance() - amount - fee);
        logTransaction(amount, true);
        System.out.println("Rút tiền thành công!");
        log(amount, fee);
        return true;
    }

    /**
     * Điều kiện rút: bội số của 10.000đ, từ 50.000đ đến 100.000.000đ và hạn mức còn lại
     * (sau khi trừ cả phí) không nhỏ hơn 50.000đ.
     */
    @Override
    public boolean isAccepted(double amount) {
        if (amount % 10_000 != 0) {
            System.out.println("Số tiền rút phải là bội số của 10.000đ");
            return false;
        }
        if (amount < MIN_WITHDRAW || amount > LOAN_ACCOUNT_MAX_BALANCE) {
            System.out.println("Số tiền rút phải từ " + String.format("%,.0f", MIN_WITHDRAW)
                    + "đ đến " + String.format("%,.0f", LOAN_ACCOUNT_MAX_BALANCE) + "đ");
            return false;
        }
        if (getBalance() - amount - getFee(amount) < MIN_REMAINING_LIMIT) {
            System.out.println("Hạn mức còn lại sau khi rút (gồm phí) phải từ "
                    + String.format("%,.0f", MIN_REMAINING_LIMIT) + "đ trở lên.");
            return false;
        }
        return true;
    }

    @Override
    public void log(double amount) {
        log(amount, getFee(amount));
    }

    private void log(double amount, double fee) {
        System.out.println("+----------+--------------------+----------+");
        System.out.printf("%30s%n", "BIÊN LAI GIAO DỊCH LOAN");
        System.out.printf("NGAY G/D: %28s%n", getReceiptTime());
        System.out.printf("ATM ID: %30s%n", "DIGITAL-BANK-ATM 2022");
        System.out.printf("SO TK: %31s%n", getAccountNumber());
        System.out.printf("SO TIEN: %29s%n", String.format("%,.0f", amount) + "đ");
        System.out.printf("SO DU: %31s%n", String.format("%,.0f", getBalance()) + "đ");
        System.out.printf("PHI + VAT: %27s%n", String.format("%,.0f", fee) + "đ");
        System.out.println("+----------+--------------------+----------+");
    }
}
