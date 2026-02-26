package pettopia.api.com.dtos;

public class OrderCustomerDTO {
    private Integer customerId;
    private String displayName;
    private String city;

    public OrderCustomerDTO() {
    }

    public OrderCustomerDTO(Integer customerId, String displayName, String city) {
        this.customerId = customerId;
        this.displayName = displayName;
        this.city = city;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}

