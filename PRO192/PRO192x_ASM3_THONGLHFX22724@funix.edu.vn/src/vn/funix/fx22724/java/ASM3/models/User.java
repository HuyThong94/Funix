package vn.funix.fx22724.java.ASM3.models;

public class User {
    private String name;
    private String customerId;

    public User() {
    }

    public User(String name, String customerId) {
        if (!validateCustomerId(customerId)) {
            throw new IllegalArgumentException("Mã CCCD không hợp lệ! Phải là chuỗi 12 ký tự số.");
        }
        this.name = name;
        this.customerId = customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCustomerId() {
        return customerId;
    }

    /**
     * Chỉ gán khi CCCD hợp lệ (chuỗi 12 chữ số), ngược lại ném IllegalArgumentException.
     */
    public void setCustomerId(String customerId) {
        if (!validateCustomerId(customerId)) {
            throw new IllegalArgumentException("Mã CCCD không hợp lệ! Phải là chuỗi 12 ký tự số.");
        }
        this.customerId = customerId;
    }

    public static boolean validateCustomerId(String customerId) {
        return customerId != null && customerId.matches("\\d{12}");
    }
}
