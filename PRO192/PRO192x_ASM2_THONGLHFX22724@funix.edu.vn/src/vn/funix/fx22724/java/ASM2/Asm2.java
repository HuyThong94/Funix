package vn.funix.fx22724.java.ASM2;

import vn.funix.fx22724.java.ASM2.models.Account;
import vn.funix.fx22724.java.ASM2.models.Bank;
import vn.funix.fx22724.java.ASM2.models.Customer;
import vn.funix.fx22724.java.ASM2.models.User;

import java.util.NoSuchElementException;
import java.util.Scanner;

public class Asm2 {
    private static final String AUTHOR = "FX22724";
    private static final String VERSION = "v2.0.0";
    private static final String LINE = "+----------+--------------------+----------+";
    private static final double MIN_BALANCE = 50_000;
    private static final Bank bank = new Bank();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        try {
            run(sc);
        } catch (NoSuchElementException e) {
            System.out.println("\nKhông còn dữ liệu nhập vào. Chương trình kết thúc.");
        }
    }

    private static void menuScreen() {
        System.out.println(" 1. Thêm khách hàng");
        System.out.println(" 2. Thêm tài khoản cho khách hàng");
        System.out.println(" 3. Hiển thị danh sách khách hàng");
        System.out.println(" 4. Tìm theo CCCD");
        System.out.println(" 5. Tìm theo tên khách hàng");
        System.out.println(" 0. Thoát");
        System.out.println(LINE);
        System.out.print("Chọn chức năng: ");
    }

    private static void run(Scanner sc) {
        System.out.println(LINE);
        System.out.println("|  NGAN HANG SO | " + AUTHOR + "@" + VERSION + "           |");
        System.out.println(LINE);
        while (true) {
            menuScreen();
            int choice = getUserChoice(sc);
            switch (choice) {
                case 1:
                    handleAddCustomer(sc);
                    break;
                case 2:
                    handleAddAccount(sc);
                    break;
                case 3:
                    handleListCustomer();
                    break;
                case 4:
                    handleCustomerByCCCD(sc);
                    break;
                case 5:
                    handleCustomerByName(sc);
                    break;
                case 0:
                    System.out.println("Chương trình kết thúc.");
                    return;
                default:
                    System.out.println("Dữ liệu không hợp lệ. Vui lòng nhập lại.");
            }
        }
    }

    // Chức năng 1: thêm khách hàng
    private static void handleAddCustomer(Scanner sc) {
        System.out.print("Nhập tên khách hàng: ");
        String name = sc.nextLine().trim();
        while (name.isEmpty()) {
            System.out.print("Tên không được để trống. Vui lòng nhập lại: ");
            name = sc.nextLine().trim();
        }
        while (true) {
            System.out.print("Nhập số CCCD (gõ 'No' để thoát): ");
            String cccd = sc.nextLine().trim();
            if (cccd.equalsIgnoreCase("No")) {
                System.out.println("Đã hủy thêm khách hàng.");
                return;
            }
            if (!User.isValidCustomerId(cccd)) {
                System.out.println("Số CCCD không hợp lệ. Vui lòng nhập lại hoặc 'No' để thoát.");
            } else if (bank.isCustomerExisted(cccd)) {
                System.out.println("Số CCCD đã có trong hệ thống. Vui lòng nhập lại hoặc 'No' để thoát.");
            } else {
                Customer customer = new Customer();
                customer.setName(name);
                customer.setCustomerId(cccd);
                bank.addCustomer(customer);
                System.out.println("Đã thêm khách hàng " + cccd + " vào danh sách");
                return;
            }
        }
    }

    // Chức năng 2: thêm tài khoản cho khách hàng
    private static void handleAddAccount(Scanner sc) {
        while (true) {
            System.out.print("Nhập CCCD khách hàng (gõ 'No' để thoát): ");
            String cccd = sc.nextLine().trim();
            if (cccd.equalsIgnoreCase("No")) {
                System.out.println("Đã hủy thêm tài khoản.");
                return;
            }
            Customer customer = bank.getCustomerById(cccd);
            if (customer != null) {
                handleAccountNumber(sc, customer);
                return;
            }
            System.out.println("Số CCCD chưa có trong hệ thống. Vui lòng nhập lại hoặc 'No' để thoát.");
        }
    }

    private static void handleAccountNumber(Scanner sc, Customer customer) {
        while (true) {
            System.out.print("Nhập mã số tài khoản gồm 6 chữ số: ");
            String stk = sc.nextLine().trim();
            if (!Account.isValidAccountNumber(stk)) {
                System.out.println("Số tài khoản không hợp lệ. Vui lòng nhập lại.");
            } else if (bank.isAccountExisted(stk)) {
                System.out.println("Số tài khoản đã có trong hệ thống. Vui lòng nhập lại.");
            } else {
                handleEnterMoney(sc, stk, customer);
                return;
            }
        }
    }

    private static void handleEnterMoney(Scanner sc, String stk, Customer customer) {
        while (true) {
            System.out.print("Nhập số dư (>= 50.000đ): ");
            String text = sc.nextLine().trim();
            if (!isValidMoney(text)) {
                System.out.println("Số dư không hợp lệ. Vui lòng nhập lại.");
                continue;
            }
            Account account = new Account();
            account.setAccountNumber(stk);
            account.setBalance(Double.parseDouble(text));
            if (bank.addAccount(customer.getCustomerId(), account)) {
                System.out.println("Đã thêm số tài khoản: " + stk + " với số dư là: "
                        + String.format("%,.0f", account.getBalance()) + "đ vào danh sách");
            }
            return;
        }
    }

    // Chức năng 3: hiển thị danh sách khách hàng
    private static void handleListCustomer() {
        if (bank.getCustomers().isEmpty()) {
            System.out.println("Danh sách khách hàng trống!");
            return;
        }
        for (Customer customer : bank.getCustomers()) {
            customer.displayInformation();
        }
    }

    // Chức năng 4: tìm chính xác theo CCCD
    private static void handleCustomerByCCCD(Scanner sc) {
        while (true) {
            System.out.print("Nhập CCCD khách hàng (gõ 'No' để thoát): ");
            String cccd = sc.nextLine().trim();
            if (cccd.equalsIgnoreCase("No")) {
                return;
            }
            Customer customer = bank.getCustomerById(cccd);
            if (customer != null) {
                customer.displayInformation();
                return;
            }
            System.out.println("Số CCCD chưa có trong hệ thống. Vui lòng nhập lại hoặc 'No' để thoát.");
        }
    }

    // Chức năng 5: tìm gần đúng theo tên, hiển thị tất cả khách hàng khớp
    private static void handleCustomerByName(Scanner sc) {
        while (true) {
            System.out.print("Nhập tên khách hàng (gõ 'No' để thoát): ");
            String keyword = sc.nextLine().trim();
            if (keyword.equalsIgnoreCase("No")) {
                return;
            }
            if (keyword.isEmpty()) {
                System.out.println("Từ khóa không được để trống. Vui lòng nhập lại.");
                continue;
            }
            boolean found = false;
            for (Customer customer : bank.getCustomers()) {
                if (customer.getName().toLowerCase().contains(keyword.toLowerCase())) {
                    customer.displayInformation();
                    found = true;
                }
            }
            if (found) {
                return;
            }
            System.out.println("Không tìm thấy khách hàng phù hợp.");
        }
    }

    private static int getUserChoice(Scanner scanner) {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Dữ liệu không hợp lệ. Vui lòng nhập lại.");
                System.out.print("Chọn chức năng: ");
            }
        }
    }

    /**
     * Số dư phải là số nguyên không âm và >= 50.000đ. Kiểm tra định dạng trước khi parse.
     */
    static boolean isValidMoney(String money) {
        return money != null && money.matches("\\d{1,15}") && Double.parseDouble(money) >= MIN_BALANCE;
    }
}
