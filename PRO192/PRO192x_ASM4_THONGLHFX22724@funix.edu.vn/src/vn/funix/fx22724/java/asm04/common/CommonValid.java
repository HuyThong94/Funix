package vn.funix.fx22724.java.asm04.common;

public class CommonValid {

    public static boolean isValidCustomerId(String customerId) {
        return customerId != null && customerId.matches("\\d{12}");
    }

    public static boolean isValidAccountNumber(String accountNumber) {
        return accountNumber != null && accountNumber.matches("\\d{6}");
    }

    /**
     * Số dư ban đầu: chuỗi toàn chữ số và >= 50.000đ.
     * Kiểm tra định dạng trước khi parse để không bị NumberFormatException.
     */
    public static boolean isValidMoney(String money) {
        return isValidMoneyTranfers(money) && Double.parseDouble(money) >= 50000;
    }

    public static boolean isValidMoneyTranfers(String money) {
        return money != null && money.matches("\\d{1,15}");
    }

    public static boolean validateAccount(String accountNumber) {
        return isValidAccountNumber(accountNumber);
    }

    /**
     * Ném CustomerIdNotValidException nếu CCCD không hợp lệ.
     */
    public static void validateCustomerId(String customerId) {
        if (!isValidCustomerId(customerId)) {
            throw new CustomerIdNotValidException("Mã CCCD không hợp lệ! Phải là chuỗi 12 ký tự số.");
        }
    }
}
