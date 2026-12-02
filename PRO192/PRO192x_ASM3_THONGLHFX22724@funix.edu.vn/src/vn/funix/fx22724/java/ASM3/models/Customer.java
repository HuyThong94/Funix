package vn.funix.fx22724.java.ASM3.models;

import java.util.ArrayList;
import java.util.List;

public class Customer extends User {
    private List<Account> accounts = new ArrayList<>();

    public Customer() {
        super();
    }

    public Customer(String name, String customerId) {
        super(name, customerId);
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts != null ? accounts : new ArrayList<>();
    }

    /**
     * Khách hàng là premium nếu có ít nhất một tài khoản premium.
     */
    public boolean isCustomerPremium() {
        for (Account account : accounts) {
            if (account.isAccountPremium()) {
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
                return false;
            }
        }
        accounts.add(newAccount);
        return true;
    }

    public double getTotalAccountBalance() {
        double totalBalance = 0;
        for (Account account : accounts) {
            totalBalance += account.getBalance();
        }
        return totalBalance;
    }

    public void displayInformation() {
        System.out.printf("%-12s | %20s | %7s | %20s%n", getCustomerId(), getName(),
                (isCustomerPremium() ? "Premium" : "Normal"), String.format("%,.0f", getTotalAccountBalance()) + "đ");
        int idx = 1;
        for (Account account : accounts) {
            System.out.printf("%-5s", idx);
            System.out.println(account);
            idx++;
        }
    }
}
