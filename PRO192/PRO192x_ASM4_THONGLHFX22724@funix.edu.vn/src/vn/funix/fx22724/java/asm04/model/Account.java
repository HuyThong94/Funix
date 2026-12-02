package vn.funix.fx22724.java.asm04.model;

import vn.funix.fx22724.java.asm04.common.CommonValid;
import vn.funix.fx22724.java.asm04.dao.AccountDao;
import vn.funix.fx22724.java.asm04.dao.CustomerDao;
import vn.funix.fx22724.java.asm04.dao.TransactionDao;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Account implements Serializable {
    private static final long serialVersionUID = 1L;
    private String accountNumber;
    private double balance;
    private String typeAccount;
    private String customerId;

    public Account() {
        super();
    }

    public Account(String accountNumber, double balance, String typeAccount) {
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
        // Kiểm tra nếu accountNumber có 6 ký tự số
        if (accountNumber != null && accountNumber.matches("\\d{6}")) {
            this.accountNumber = accountNumber;
        } else {
            System.out.println("Số tài khoản không hợp lệ! Phải là chuỗi 6 ký tự số.");
        }
    }

    public double getBalance() {
        return balance;
    }

    public List<Transaction> getTransactions() {
        List<Transaction> transactions = TransactionDao.list();
        List<Transaction> lstTransaction = new ArrayList<>();
        for(Transaction transaction : transactions) {
            if(transaction.getAccountNumber().equals(this.accountNumber)) {
                lstTransaction.add(transaction);
            }
        }
        lstTransaction.sort(Comparator.comparing(Transaction::getTime).reversed());
        return lstTransaction;
    }

    public boolean isAccountPremium() {
        return balance >= 10000000;
    }

    public Customer getCustomer() {
        List<Customer> lstCustomer = CustomerDao.list();
        for (Customer customer : lstCustomer) {
            if (customer.getCustomerId().equals(customerId)) {
                return customer;
            }
        }
        return null;
    }

    public void displayTransactions(Transaction transaction) {
        System.out.printf("%-5s %-8s | %20s | %19s | %-8s%n", "[GD]", getAccountNumber(),
                String.format("%,.0f", transaction.getAmount()) + "đ", transaction.getTime(), transaction.getType());
    }

    public void displayTransactionsList() {
        List<Transaction> transactions = getTransactions();
        if (transactions.isEmpty()) {
            System.out.println("Chưa có giao dịch nào.");
            return;
        }
        for (Transaction transaction : transactions) {
            displayTransactions(transaction);
        }
    }

    public void createTransaction(double amount, String time, boolean status, String type) {
        Transaction transaction = new Transaction(getAccountNumber(), amount, time, status, type);
        List<Transaction> transactions = TransactionDao.list();
        transactions.add(transaction);
        try {
            TransactionDao.save(transactions);
        } catch (IOException e) {
            System.out.println("Không thể lưu giao dịch: " + e.getMessage());
        }
    }

    /**
     * Nhập số tài khoản và số dư ban đầu, mỗi bước lặp lại tới khi hợp lệ.
     */
    public void input(Scanner sc) {
        DigitalBank bank = new DigitalBank();
        while (true) {
            System.out.print("Nhập số tài khoản gồm 6 chữ số: ");
            String stk = sc.nextLine().trim();
            if (!CommonValid.isValidAccountNumber(stk)) {
                System.out.println("Số tài khoản không hợp lệ. Vui lòng nhập lại.");
                continue;
            }
            setAccountNumber(stk);
            if (bank.isAccountExisted(AccountDao.list(), this)) {
                System.out.println("Số tài khoản đã có trong hệ thống. Vui lòng nhập lại.");
                continue;
            }
            break;
        }
        while (true) {
            System.out.print("Nhập số dư tài khoản >= 50000đ: ");
            String balance = sc.nextLine().trim();
            if (CommonValid.isValidMoney(balance)) {
                setTypeAccount("SAVING");
                setBalance(Double.parseDouble(balance));
                break;
            }
            System.out.println("Số dư không hợp lệ. Vui lòng nhập lại.");
        }
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    /**
     * Thời điểm hiện tại theo định dạng yyyy/MM/dd HH:mm:ss, dùng chung cho biên lai và lịch sử giao dịch
     * (định dạng này sắp xếp theo chuỗi cũng đúng thứ tự thời gian).
     */
    public static String getDateTime() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
        return LocalDateTime.now().format(formatter);
    }

    @Override
    public String toString() {
        String balanceFormatted = String.format("%,.0f", getBalance()) + "đ";
        return String.format(" %-5s | %32s %20s%n", getAccountNumber(), "", balanceFormatted);
    }
}

