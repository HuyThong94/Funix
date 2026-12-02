package vn.funix.fx22724.java.ASM3.models;

public class DigitalBank extends Bank {

    /**
     * Tạo khách hàng mới cho ngân hàng. Bỏ qua nếu CCCD không hợp lệ hoặc đã tồn tại.
     */
    public boolean addCustomer(String customerId, String name) {
        if (!User.validateCustomerId(customerId)) {
            System.out.println("Mã CCCD không hợp lệ! Phải là chuỗi 12 ký tự số.");
            return false;
        }
        if (isCustomerExisted(customerId)) {
            System.out.println("Khách hàng đã tồn tại!");
            return false;
        }
        getCustomers().add(new DigitalCustomer(customerId, name));
        System.out.println("Thêm khách hàng thành công!");
        return true;
    }

    /**
     * @return khách hàng có CCCD tương ứng, hoặc null nếu không có trong ngân hàng.
     */
    @Override
    public DigitalCustomer getCustomerById(String customerId) {
        Customer customer = super.getCustomerById(customerId);
        return customer instanceof DigitalCustomer ? (DigitalCustomer) customer : null;
    }

    public boolean withdraw(String customerId, String accountNumber, double amount) {
        DigitalCustomer customer = getCustomerById(customerId);
        if (customer == null) {
            System.out.println("Khách hàng không tồn tại!");
            return false;
        }
        return customer.withdraw(accountNumber, amount);
    }
}
