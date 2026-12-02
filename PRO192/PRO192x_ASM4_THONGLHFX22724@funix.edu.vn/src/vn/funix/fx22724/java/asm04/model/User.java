package vn.funix.fx22724.java.asm04.model;

import vn.funix.fx22724.java.asm04.common.CommonValid;

import java.io.Serializable;

public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private String customerId;

    public User(){}

    /**
     * @throws vn.funix.fx22724.java.asm04.common.CustomerIdNotValidException nếu CCCD không hợp lệ
     */
    public User(String name, String customerId) {
        CommonValid.validateCustomerId(customerId);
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
    public void setCustomerId(String customerId) {
        CommonValid.validateCustomerId(customerId); // ném CustomerIdNotValidException nếu sai
        this.customerId = customerId;
    }

}

