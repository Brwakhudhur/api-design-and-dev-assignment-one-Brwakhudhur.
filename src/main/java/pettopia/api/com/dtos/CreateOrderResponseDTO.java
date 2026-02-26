package pettopia.api.com.dtos;

import java.util.List;

/**
 * Response DTO for created order
 */
public class CreateOrderResponseDTO {
    private Integer orderId;
    private String message;
    private List<HateoasLink> links;

    public CreateOrderResponseDTO() {
    }

    public CreateOrderResponseDTO(Integer orderId, String message, List<HateoasLink> links) {
        this.orderId = orderId;
        this.message = message;
        this.links = links;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<HateoasLink> getLinks() {
        return links;
    }

    public void setLinks(List<HateoasLink> links) {
        this.links = links;
    }
}

