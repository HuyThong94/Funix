package vn.funix.fx22724.java.ASM3.models;

import vn.funix.fx22724.java.ASM3.Withdraw;

public class DigitalCustomer extends Customer {

    public DigitalCustomer(String customerId, String name) {
        super(name, customerId);
    }

    @Override
    public boolean addAccount(Account account) {
        if (isAccountExisted(account.getAccountNumber())) {
            System.out.println("Tài khoản đã tồn tại!");
            return false;
        }
        return super.addAccount(account);
    }

    public boolean isAccountExisted(String accountNumber) {
        return getAccountByAccountNumber(accountNumber) != null;
    }

    /**
     * @return tài khoản có số tương ứng, hoặc null nếu khách hàng không có.
     */
    public Account getAccountByAccountNumber(String accountNumber) {
        for (Account account : getAccounts()) {
            if (account.getAccountNumber().equals(accountNumber)) {
                return account;
            }
        }
        return null;
    }

    /**
     * Rút tiền từ tài khoản có số tương ứng, gọi withdraw của tài khoản đó.
     */
    public boolean withdraw(String accountNumber, double amount) {
        Account account = getAccountByAccountNumber(accountNumber);
        if (account == null) {
            System.out.println("Tài khoản không tồn tại!");
            return false;
        }
        if (!(account instanceof Withdraw)) {
            System.out.println("Loại tài khoản này không hỗ trợ rút tiền!");
            return false;
        }
        return ((Withdraw) account).withdraw(amount);
    }

    @Override
    public void displayInformation() {
        System.out.printf("%-12s | %20s | %7s | %20s%n", getCustomerId(), getName(),
                (isCustomerPremium() ? "Premium" : "Normal"), String.format("%,.0f", getTotalAccountBalance()) + "đ");
        System.out.println("Danh sách tài khoản:");
        if (getAccounts().isEmpty()) {
            System.out.println("(chưa có tài khoản nào)");
            return;
        }
        int idx = 1;
        for (Account account : getAccounts()) {
            System.out.printf("%-5s", idx);
            System.out.println(account);
            idx++;
        }
    }

    public void displayTransactions() {
        boolean hasTransaction = false;
        for (Account account : getAccounts()) {
            for (Transaction transaction : account.getTransactions()) {
                if (!hasTransaction) {
                    System.out.printf("%-5s %-6s | %16s | %19s | %-7s | %36s%n",
                            "[GD]", "TK", "So tien", "Thoi gian", "Ket qua", "Ma giao dich");
                    hasTransaction = true;
                }
                System.out.printf("%-5s %-6s | %16s | %19s | %-7s | %36s%n", "[GD]", account.getAccountNumber(),
                        String.format("%,.0f", transaction.getAmount()) + "đ", transaction.getTime(),
                        transaction.isStatus() ? "OK" : "FAILED", transaction.getId());
            }
        }
        if (!hasTransaction) {
            System.out.println("Chưa có giao dịch nào.");
        }
    }
}
