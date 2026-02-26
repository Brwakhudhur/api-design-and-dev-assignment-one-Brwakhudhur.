package pettopia.api.com.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO for creating a new order
 */
public class CreateOrderRequestDTO {

    @NotNull(message = "customerId is required")
    private Integer customerId;

    @NotNull(message = "paymentMethod is required")
    @NotBlank(message = "paymentMethod cannot be blank")
    private String paymentMethod;

    private String discountCode;

    @NotNull(message = "items are required")
    @NotEmpty(message = "items cannot be empty")
    @Valid
    private List<OrderItemRequestDTO> items;

    public CreateOrderRequestDTO() {
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getDiscountCode() {
        return discountCode;
    }

    public void setDiscountCode(String discountCode) {
        this.discountCode = discountCode;
    }

    public List<OrderItemRequestDTO> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequestDTO> items) {
        this.items = items;
    }

    /**
     * Nested DTO for order items in the request
     */
    public static class OrderItemRequestDTO {

        @NotNull(message = "productId is required")
        private Integer productId;

        @NotNull(message = "quantity is required")
        @Min(value = 1, message = "quantity must be at least 1")
        private Integer quantity;

        public OrderItemRequestDTO() {
        }

        public Integer getProductId() {
            return productId;
        }

        public void setProductId(Integer productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
}

