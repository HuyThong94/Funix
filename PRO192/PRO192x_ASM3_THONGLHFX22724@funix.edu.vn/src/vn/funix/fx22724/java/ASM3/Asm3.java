package vn.funix.fx22724.java.ASM3;

import vn.funix.fx22724.java.ASM3.models.Account;
import vn.funix.fx22724.java.ASM3.models.DigitalBank;
import vn.funix.fx22724.java.ASM3.models.DigitalCustomer;
import vn.funix.fx22724.java.ASM3.models.LoanAccount;
import vn.funix.fx22724.java.ASM3.models.SavingsAccount;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Asm3 {
    private static final String AUTHOR = "FX22724";
    private static final String VERSION = "v3.0.0";
    private static final String LINE = "+----------+--------------------+----------+";
    private static final double MIN_BALANCE = 50_000;
    private static final Scanner sc = new Scanner(System.in);
    private static final DigitalBank activeBank = new DigitalBank();
    private static final String CUSTOMER_ID = "042094005195";
    private static final String CUSTOMER_NAME = "Luong Huy Thong";

    public static void main(String[] args) {
        activeBank.addCustomer(CUSTOMER_ID, CUSTOMER_NAME);
        try {
            run();
        } catch (NoSuchElementException e) {
            System.out.println("\nKhông còn dữ liệu nhập vào. Chương trình kết thúc.");
        }
    }

    private static void menuScreen() {
        System.out.println(" 1. Thông tin khách hàng");
        System.out.println(" 2. Thêm tài khoản ATM");
        System.out.println(" 3. Thêm tài khoản tín dụng");
        System.out.println(" 4. Rút tiền");
        System.out.println(" 5. Lịch sử giao dịch");
        System.out.println(" 0. Thoát");
        System.out.println(LINE);
        System.out.print("Chọn chức năng: ");
    }

    private static void run() {
        System.out.println(LINE);
        System.out.println("|  NGAN HANG SO | " + AUTHOR + "@" + VERSION + "           |");
        System.out.println(LINE);
        while (true) {
            menuScreen();
            int choice = getUserChoice();
            switch (choice) {
                case 1:
                    showCustomer();
                    break;
                case 2:
                    handleAddSavingsAccount();
                    break;
                case 3:
                    handleAddLoanAccount();
                    break;
                case 4:
                    handleWithdrawMoney();
                    break;
                case 5:
                    handleTransaction();
                    break;
                case 0:
                    System.out.println("Chương trình kết thúc.");
                    return;
                default:
                    System.out.println("Dữ liệu không hợp lệ. Vui lòng nhập lại.");
            }
        }
    }

    // Chức năng 1
    private static void showCustomer() {
        DigitalCustomer customer = activeBank.getCustomerById(CUSTOMER_ID);
        if (customer != null) {
            customer.displayInformation();
        }
    }

    /**
     * Hỏi số tài khoản cho tới khi hợp lệ và chưa tồn tại trong ngân hàng.
     */
    private static String inputNewAccountNumber() {
        while (true) {
            System.out.print("Nhập mã số tài khoản gồm 6 chữ số: ");
            String accountNumber = sc.nextLine().trim();
            if (!Account.validateAccount(accountNumber)) {
                System.out.println("Số tài khoản không hợp lệ. Vui lòng nhập lại.");
            } else if (activeBank.isAccountExisted(accountNumber)) {
                System.out.println("Số tài khoản đã có trong hệ thống. Vui lòng nhập lại.");
            } else {
                return accountNumber;
            }
        }
    }

    // Chức năng 2: thêm tài khoản ATM
    private static void handleAddSavingsAccount() {
        String accountNumber = inputNewAccountNumber();
        double balance;
        while (true) {
            System.out.print("Nhập số dư ban đầu (>= 50.000đ): ");
            String text = sc.nextLine().trim();
            if (isValidMoney(text) && Double.parseDouble(text) >= MIN_BALANCE) {
                balance = Double.parseDouble(text);
                break;
            }
            System.out.println("Số dư không hợp lệ. Vui lòng nhập lại.");
        }
        if (activeBank.getCustomerById(CUSTOMER_ID).addAccount(new SavingsAccount(accountNumber, balance))) {
            System.out.println("Đã thêm số tài khoản: " + accountNumber + " với số dư là: "
                    + String.format("%,.0f", balance) + "đ vào danh sách");
        }
    }

    // Chức năng 3: thêm tài khoản tín dụng (hạn mức cố định 100.000.000đ)
    private static void handleAddLoanAccount() {
        String accountNumber = inputNewAccountNumber();
        if (activeBank.getCustomerById(CUSTOMER_ID).addAccount(new LoanAccount(accountNumber))) {
            System.out.println("Đã thêm tài khoản tín dụng: " + accountNumber + " với hạn mức "
                    + String.format("%,.0f", LoanAccount.LOAN_ACCOUNT_MAX_BALANCE) + "đ");
        }
    }

    // Chức năng 4: rút tiền
    private static void handleWithdrawMoney() {
        DigitalCustomer customer = activeBank.getCustomerById(CUSTOMER_ID);
        List<Account> accounts = customer.getAccounts();
        if (accounts.isEmpty()) {
            System.out.println("Danh sách tài khoản của khách hàng trống.");
            return;
        }
        customer.displayInformation();
        int idx;
        while (true) {
            System.out.print("Chọn tài khoản (1-" + accounts.size() + ", 0 để quay lại): ");
            idx = getNumber();
            if (idx == 0) {
                return;
            }
            if (idx >= 1 && idx <= accounts.size()) {
                break;
            }
            System.out.println("Dữ liệu không hợp lệ. Vui lòng nhập lại.");
        }
        double amount;
        while (true) {
            System.out.print("Nhập số tiền: ");
            String text = sc.nextLine().trim();
            if (isValidMoney(text)) {
                amount = Double.parseDouble(text);
                break;
            }
            System.out.println("Số tiền không hợp lệ. Vui lòng nhập lại.");
        }
        activeBank.withdraw(CUSTOMER_ID, accounts.get(idx - 1).getAccountNumber(), amount);
    }

    // Chức năng 5: lịch sử giao dịch
    private static void handleTransaction() {
        System.out.println(LINE);
        DigitalCustomer customer = activeBank.getCustomerById(CUSTOMER_ID);
        if (customer != null) {
            customer.displayInformation();
            System.out.println();
            customer.displayTransactions();
        }
    }

    private static int getUserChoice() {
        return getNumber("Chọn chức năng: ");
    }

    private static int getNumber() {
        return getNumber("Nhập lại: ");
    }

    private static int getNumber(String retryPrompt) {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Dữ liệu không hợp lệ. Vui lòng nhập lại.");
                System.out.print(retryPrompt);
            }
        }
    }

    /**
     * Số tiền là chuỗi chữ số dương. Kiểm tra định dạng trước khi parse để không bị NumberFormatException.
     */
    static boolean isValidMoney(String money) {
        return money != null && money.matches("\\d{1,15}") && Double.parseDouble(money) > 0;
    }
}
