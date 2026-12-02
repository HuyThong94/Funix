package vn.funix.fx22724.java.ASM3.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Account {
    private String accountNumber;
    private double balance;
    private final List<Transaction> transactions = new ArrayList<>();
    private String typeAccount;

    public Account() {
    }

    /**
     * @throws IllegalArgumentException nếu số tài khoản không phải chuỗi 6 chữ số
     */
    public Account(String accountNumber, double balance, String typeAccount) {
        if (!validateAccount(accountNumber)) {
            throw new IllegalArgumentException("Số tài khoản không hợp lệ! Phải là chuỗi 6 ký tự số.");
        }
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.typeAccount = typeAccount;
    }

    public String getTypeAccount() {
        return typeAccount;
    }

    public void setTypeAccount(String typeAccount) {
        this.typeAccount = typeAccount;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        if (!validateAccount(accountNumber)) {
            throw new IllegalArgumentException("Số tài khoản không hợp lệ! Phải là chuỗi 6 ký tự số.");
        }
        this.accountNumber = accountNumber;
    }

    /**
     * Số tài khoản hợp lệ là chuỗi 6 chữ số.
     */
    public static boolean validateAccount(String accountNumber) {
        return accountNumber != null && accountNumber.matches("\\d{6}");
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    /**
     * Tài khoản premium nếu số dư tối thiểu 10.000.000đ.
     */
    public boolean isAccountPremium() {
        return balance >= 10_000_000;
    }

    public void logTransaction(double amount, boolean success) {
        transactions.add(new Transaction(accountNumber, amount, success));
    }

    /**
     * Thời điểm in trên biên lai: lấy đúng thời gian của giao dịch vừa ghi để biên lai và lịch sử khớp nhau.
     */
    protected String getReceiptTime() {
        return transactions.isEmpty() ? getDateTime() : transactions.get(transactions.size() - 1).getTime();
    }

    /**
     * Thời điểm hiện tại theo định dạng yyyy/MM/dd HH:mm:ss, dùng chung cho biên lai và lịch sử giao dịch.
     */
    public static String getDateTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
        return LocalDateTime.now().format(formatter);
    }

    @Override
    public String toString() {
        return String.format("%-6s | %-8s | %20s", getAccountNumber(), getTypeAccount(),
                String.format("%,.0f", getBalance()) + "đ");
    }
}
