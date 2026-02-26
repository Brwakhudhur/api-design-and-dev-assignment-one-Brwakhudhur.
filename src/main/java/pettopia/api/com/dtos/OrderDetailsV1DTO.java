package pettopia.api.com.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.util.List;

/**
 * Version 1 DTO for Order Details
 * Discount structure: flat "discount" field with code as a string
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OrderDetailsV1DTO {
    private Integer orderId;
    private String orderDate;
    private String status;
    private String paymentMethod;
    private OrderCustomerDTO customer;
    private List<OrderItemDTO> items;
    private Integer itemsCount;
    private BigDecimal subtotal;
    private BigDecimal total;
    private String currency;
    private Boolean discountApplied;
    private String discount; // V1: discount code as string, only included when discountApplied=true
    private ConsistencyCheck consistencyCheck;
    private List<HateoasLink> links;

    public OrderDetailsV1DTO() {
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public OrderCustomerDTO getCustomer() {
        return customer;
    }

    public void setCustomer(OrderCustomerDTO customer) {
        this.customer = customer;
    }

    public List<OrderItemDTO> getItems() {
        return items;
    }

    public void setItems(List<OrderItemDTO> items) {
        this.items = items;
    }

    public Integer getItemsCount() {
        return itemsCount;
    }

    public void setItemsCount(Integer itemsCount) {
        this.itemsCount = itemsCount;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Boolean getDiscountApplied() {
        return discountApplied;
    }

    public void setDiscountApplied(Boolean discountApplied) {
        this.discountApplied = discountApplied;
    }

    public String getDiscount() {
        return discount;
    }

    public void setDiscount(String discount) {
        this.discount = discount;
    }

    public ConsistencyCheck getConsistencyCheck() {
        return consistencyCheck;
    }

    public void setConsistencyCheck(ConsistencyCheck consistencyCheck) {
        this.consistencyCheck = consistencyCheck;
    }

    public List<HateoasLink> getLinks() {
        return links;
    }

    public void setLinks(List<HateoasLink> links) {
        this.links = links;
    }

    /**
     * Nested class for consistency check
     */
    public static class ConsistencyCheck {
        private Boolean totalsMatch;
        private BigDecimal delta;

        public ConsistencyCheck() {
        }

        public ConsistencyCheck(Boolean totalsMatch, BigDecimal delta) {
            this.totalsMatch = totalsMatch;
            this.delta = delta;
        }

        public Boolean getTotalsMatch() {
            return totalsMatch;
        }

        public void setTotalsMatch(Boolean totalsMatch) {
            this.totalsMatch = totalsMatch;
        }

        public BigDecimal getDelta() {
            return delta;
        }

        public void setDelta(BigDecimal delta) {
            this.delta = delta;
        }
    }
}

