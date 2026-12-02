package vn.funix.fx22724.java.ASM2.models;

public class Account {
    private String accountNumber;
    private double balance;

    public Account() {
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    /**
     * Số tài khoản gồm 6 chữ số, sai thì ném IllegalArgumentException (không để accountNumber = null).
     */
    public void setAccountNumber(String accountNumber) {
        if (!isValidAccountNumber(accountNumber)) {
            throw new IllegalArgumentException("Số tài khoản không hợp lệ! Phải là chuỗi 6 ký tự số.");
        }
        this.accountNumber = accountNumber;
    }

    public static boolean isValidAccountNumber(String accountNumber) {
        return accountNumber != null && accountNumber.matches("\\d{6}");
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    /**
     * Tài khoản premium nếu số dư tối thiểu 10.000.000đ.
     */
    public boolean isPremiumAccount() {
        return balance >= 10_000_000;
    }

    @Override
    public String toString() {
        String balanceFormatted = String.format("%,.0f", getBalance()) + "đ";
        return String.format(" %-6s | %32s %20s", getAccountNumber(), "", balanceFormatted);
    }
}
