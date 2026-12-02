package vn.funix.fx22724.java.ASM2.models;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Bank {
    private final String id;
    private final List<Customer> customers;

    public Bank() {
        // Tạo ID ngẫu nhiên cho ngân hàng
        this.id = UUID.randomUUID().toString();
        this.customers = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    /**
     * Chỉ thêm khách hàng khi CCCD chưa tồn tại.
     *
     * @return true nếu thêm thành công
     */
    public boolean addCustomer(Customer newCustomer) {
        if (isCustomerExisted(newCustomer.getCustomerId())) {
            System.out.println("Khách hàng với CCCD này đã tồn tại!");
            return false;
        }
        customers.add(newCustomer);
        return true;
    }

    /**
     * Chỉ thêm tài khoản cho khách hàng có trong ngân hàng, tận dụng Customer.addAccount.
     * Số tài khoản không được trùng với bất kỳ tài khoản nào trong ngân hàng.
     *
     * @return true nếu thêm thành công
     */
    public boolean addAccount(String customerId, Account account) {
        Customer customer = getCustomerById(customerId);
        if (customer == null) {
            System.out.println("Khách hàng không tồn tại!");
            return false;
        }
        if (isAccountExisted(account.getAccountNumber())) {
            System.out.println("Số tài khoản đã có trong hệ thống!");
            return false;
        }
        return customer.addAccount(account);
    }

    /**
     * @return true nếu số tài khoản đã thuộc về một khách hàng bất kỳ trong ngân hàng.
     */
    public boolean isAccountExisted(String accountNumber) {
        for (Customer customer : customers) {
            for (Account account : customer.getAccounts()) {
                if (account.getAccountNumber().equals(accountNumber)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * @return true nếu khách hàng đã tồn tại trong ngân hàng.
     */
    public boolean isCustomerExisted(String customerId) {
        return getCustomerById(customerId) != null;
    }

    /**
     * @return khách hàng có CCCD tương ứng, hoặc null nếu không có.
     */
    public Customer getCustomerById(String customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId().equals(customerId)) {
                return customer;
            }
        }
        return null;
    }

    public List<Customer> getCustomers() {
        return customers;
    }
}
