package vn.funix.fx22724.java.asm04.model;

import vn.funix.fx22724.java.asm04.common.CustomerIdNotValidException;
import vn.funix.fx22724.java.asm04.dao.CustomerDao;
import vn.funix.fx22724.java.asm04.service.TextFileService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class DigitalBank extends Bank {

    public static void showCustomers() {
        List<Customer> lstCustomers = CustomerDao.list();
        if (lstCustomers.isEmpty()) {
            System.out.println("Chưa có khách hàng nào trong danh sách!");
        } else {
            for (Customer customer : lstCustomers) {
                customer.displayInformation();
            }
        }
    }

    /**
     * Đọc khách hàng từ file text (mỗi dòng: customerId,name), bỏ qua dòng sai định dạng,
     * thiếu tên, CCCD không hợp lệ hoặc đã tồn tại, rồi lưu vào customers.dat.
     */
    public void addCustomers(String fileName) {
        List<List<String>> rows = TextFileService.readFile(fileName);
        if (rows.isEmpty()) {
            return;
        }
        List<Customer> lstCustomers = CustomerDao.list();
        List<Customer> newCustomers = new ArrayList<>();
        for (List<String> row : rows) {
            if (row.size() < 2 || row.get(1).trim().isEmpty()) {
                System.out.println("Dòng dữ liệu thiếu mã CCCD hoặc tên, bỏ qua: " + String.join(",", row));
                continue;
            }
            Customer customer;
            try {
                customer = new Customer(row);
            } catch (CustomerIdNotValidException e) {
                System.out.println("Mã CCCD " + row.get(0).trim() + " không hợp lệ, thêm khách hàng không thành công");
                continue;
            }
            if (isCustomerExisted(lstCustomers, customer)) {
                System.out.println("Khách hàng " + customer.getCustomerId() + " đã tồn tại, thêm khách hàng không thành công");
            } else {
                lstCustomers.add(customer);
                newCustomers.add(customer);
            }
        }
        if (newCustomers.isEmpty()) {
            return;
        }
        try {
            CustomerDao.save(lstCustomers);
            for (Customer c : newCustomers) {
                System.out.println("Đã thêm khách hàng " + c.getCustomerId() + " thành công");
            }
        } catch (IOException e) {
            System.out.println("Không thể lưu danh sách khách hàng: " + e.getMessage());
        }
    }

    /**
     * Tạo tài khoản ATM mới cho khách hàng, lưu vào accounts.dat và ghi giao dịch DEPOSIT ban đầu.
     */
    public void addSavingAccount(Scanner sc, String customerId) {
        Customer customer = getCustomerById(CustomerDao.list(), customerId);
        if (customer == null) {
            System.out.println("Mã số khách hàng chưa có trong hệ thống.");
            return;
        }
        SavingsAccount account = new SavingsAccount();
        account.input(sc);
        // Chỉ ghi giao dịch nạp tiền ban đầu khi tài khoản đã lưu thành công
        if (customer.addAccount(account)) {
            account.createTransaction(account.getBalance(), Account.getDateTime(), true, "DEPOSIT");
        }
    }

    public void withdraw(Scanner sc, String customerId) {
        Customer customer = getCustomerById(CustomerDao.list(), customerId);
        if (customer == null) {
            System.out.println("Mã số khách hàng chưa có trong hệ thống.");
            return;
        }
        customer.displayInformation();
        customer.withdraw(sc);
    }

    public void transfer(Scanner sc, String customerId) {
        Customer customer = getCustomerById(CustomerDao.list(), customerId);
        if (customer == null) {
            System.out.println("Mã số khách hàng chưa có trong hệ thống.");
            return;
        }
        customer.displayInformation();
        customer.transfer(sc);
    }

    /**
     * @return true nếu số tài khoản của newAccount đã có trong danh sách.
     */
    public boolean isAccountExisted(List<Account> accountList, Account newAccount) {
        String accountNumber = newAccount.getAccountNumber();
        for (Account account : accountList) {
            if (account.getAccountNumber().equals(accountNumber)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isCustomerExisted(List<Customer> customers, Customer newCustomer) {
        String customerId = newCustomer.getCustomerId();
        for (Customer customer : customers) {
            if (customer.getCustomerId() != null && customer.getCustomerId().equals(customerId)) {
                return true;
            }
        }
        return false;
    }

    public Customer getCustomerById(List<Customer> customers, String customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId() != null && customer.getCustomerId().equals(customerId)) {
                return customer;
            }
        }
        return null;
    }
}
