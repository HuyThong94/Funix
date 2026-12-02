package vn.funix.fx22724.java.ASM2.models;

import java.util.ArrayList;
import java.util.List;

public class Customer extends User {
    private final List<Account> accounts = new ArrayList<>();

    public Customer() {
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    /**
     * Khách hàng là premium nếu có ít nhất một tài khoản premium.
     */
    public boolean isPremiumAccount() {
        for (Account account : accounts) {
            if (account.isPremiumAccount()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Chỉ thêm tài khoản khi số tài khoản chưa tồn tại.
     *
     * @return true nếu thêm thành công
     */
    public boolean addAccount(Account newAccount) {
        for (Account account : accounts) {
            if (account.getAccountNumber().equals(newAccount.getAccountNumber())) {
                System.out.println("Tài khoản đã tồn tại!");
                return false;
            }
        }
        accounts.add(newAccount);
        return true;
    }

    public double getBalance() {
        double totalBalance = 0;
        for (Account account : accounts) {
            totalBalance += account.getBalance();
        }
        return totalBalance;
    }

    public void displayInformation() {
        System.out.printf("%-12s | %20s | %7s | %20s%n", getCustomerId(), getName(),
                (isPremiumAccount() ? "Premium" : "Normal"), String.format("%,.0f", getBalance()) + "đ");
        int idx = 1;
        for (Account account : accounts) {
            System.out.printf("%-5s", idx);
            System.out.println(account);
            idx++;
        }
    }
}
