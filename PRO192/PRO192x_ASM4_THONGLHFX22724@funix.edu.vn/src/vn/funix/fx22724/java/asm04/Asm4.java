package vn.funix.fx22724.java.asm04;

import vn.funix.fx22724.java.asm04.common.CommonValid;
import vn.funix.fx22724.java.asm04.common.CustomerIdNotValidException;
import vn.funix.fx22724.java.asm04.dao.CustomerDao;
import vn.funix.fx22724.java.asm04.model.Customer;
import vn.funix.fx22724.java.asm04.model.DigitalBank;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Asm4 {
    private static final String AUTHOR = "FX22724";
    private static final String VERSION = "v4.0.0";
    private static final String LINE = "+----------+--------------------+----------+";
    private static final Scanner sc = new Scanner(System.in);
    private static final DigitalBank activeBank = new DigitalBank();

    public static void main(String[] args) {
        try {
            run();
        } catch (NoSuchElementException e) {
            System.out.println("\nKhông còn dữ liệu nhập vào. Chương trình kết thúc.");
        }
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
                    DigitalBank.showCustomers();
                    break;
                case 2:
                    handleAddCustomers();
                    break;
                case 3:
                    handleAddAccount();
                    break;
                case 4:
                    handleTransfer();
                    break;
                case 5:
                    handleWithdraw();
                    break;
                case 6:
                    handleTransactionHistory();
                    break;
                case 0:
                    System.out.println("Chương trình kết thúc.");
                    return;
                default:
                    System.out.println("Dữ liệu không hợp lệ. Vui lòng nhập lại.");
            }
        }
    }

    public static void menuScreen() {
        System.out.println(LINE);
        System.out.println(" 1. Danh sách khách hàng");
        System.out.println(" 2. Nhập danh sách khách hàng");
        System.out.println(" 3. Thêm tài khoản ATM");
        System.out.println(" 4. Chuyển tiền");
        System.out.println(" 5. Rút tiền");
        System.out.println(" 6. Tra cứu lịch sử giao dịch");
        System.out.println(" 0. Thoát");
        System.out.println(LINE);
        System.out.print("Chọn chức năng: ");
    }

    private static int getUserChoice() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Dữ liệu không hợp lệ. Vui lòng nhập lại.");
                System.out.print("Chọn chức năng: ");
            }
        }
    }

    /**
     * Hỏi mã số khách hàng cho tới khi nhập đúng và khách hàng có trong hệ thống.
     *
     * @return mã khách hàng, hoặc null nếu người dùng gõ "exit" để quay lại menu.
     */
    private static String inputExistingCustomerId() {
        while (true) {
            System.out.print("Nhập mã số của khách hàng (exit để quay lại): ");
            String customerId = sc.nextLine().trim();
            if (customerId.equalsIgnoreCase("exit")) {
                return null;
            }
            try {
                CommonValid.validateCustomerId(customerId);
            } catch (CustomerIdNotValidException e) {
                System.out.println(e.getMessage() + " Vui lòng nhập lại.");
                continue;
            }
            List<Customer> customers = CustomerDao.list();
            if (activeBank.getCustomerById(customers, customerId) == null) {
                System.out.println("Mã số khách hàng chưa có trong hệ thống. Vui lòng nhập lại.");
                continue;
            }
            return customerId;
        }
    }

    // Chức năng 2
    private static void handleAddCustomers() {
        System.out.println(LINE);
        System.out.print("Nhập đường dẫn đến tệp: ");
        String fileName = sc.nextLine().trim();
        activeBank.addCustomers(fileName);
    }

    // Chức năng 3
    private static void handleAddAccount() {
        String customerId = inputExistingCustomerId();
        if (customerId != null) {
            activeBank.addSavingAccount(sc, customerId);
        }
    }

    // Chức năng 4
    private static void handleTransfer() {
        String customerId = inputExistingCustomerId();
        if (customerId != null) {
            activeBank.transfer(sc, customerId);
        }
    }

    // Chức năng 5
    private static void handleWithdraw() {
        String customerId = inputExistingCustomerId();
        if (customerId != null) {
            activeBank.withdraw(sc, customerId);
        }
    }

    // Chức năng 6
    private static void handleTransactionHistory() {
        String customerId = inputExistingCustomerId();
        if (customerId != null) {
            Customer customer = activeBank.getCustomerById(CustomerDao.list(), customerId);
            customer.displayTransactionInformation();
        }
    }
}
