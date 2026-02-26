package pettopia.api.com.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pettopia.api.com.dtos.*;
import pettopia.api.com.entities.*;
import pettopia.api.com.exceptions.ResourceNotFoundException;
import pettopia.api.com.repositories.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for Order operations
 * Uses Dependency Injection (Spring's IoC container automatically injects dependencies)
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final DiscountCodeRepository discountCodeRepository;
    private final OrderStatusRepository orderStatusRepository;

    @Value("${pettopia.currency:EUR}")
    private String currency;

    /**
     * Constructor injection (similar to Unity's constructor injection)
     * Spring automatically resolves and injects these dependencies
     */
    @Autowired
    public OrderService(OrderRepository orderRepository,
                        CustomerRepository customerRepository,
                        ProductRepository productRepository,
                        DiscountCodeRepository discountCodeRepository,
                        OrderStatusRepository orderStatusRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.discountCodeRepository = discountCodeRepository;
        this.orderStatusRepository = orderStatusRepository;
    }

    /**
     * Retrieve order details by ID
     */
    public Order getOrderById(Integer orderId) {
        return orderRepository.findByIdWithDetails(orderId)
                .orElse(null);
    }

    /**
     * Build OrderDetailsV1DTO from Order entity
     */
    public OrderDetailsV1DTO buildOrderDetailsV1(Order order) {
        OrderDetailsV1DTO dto = new OrderDetailsV1DTO();

        dto.setOrderId(order.getOrderId());
        dto.setOrderDate(order.getOrderDate().toLocalDate().toString());
        dto.setStatus(order.getOrderStatus() != null ? order.getOrderStatus().getStatus() : "Unknown");
        dto.setPaymentMethod(order.getPaymentMethod());

        // Customer
        if (order.getCustomer() != null) {
            dto.setCustomer(buildCustomerDTO(order.getCustomer()));
        }

        // Items
        List<OrderItemDTO> items = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        if (order.getOrderItems() != null) {
            for (OrderItem oi : order.getOrderItems()) {
                OrderItemDTO itemDto = new OrderItemDTO();
                itemDto.setProductId(oi.getProduct().getProductId());
                itemDto.setProductName(oi.getProduct().getName());
                itemDto.setQuantity(oi.getQuantity());
                itemDto.setUnitPrice(oi.getPrice());

                BigDecimal lineTotal = oi.getPrice().multiply(new BigDecimal(oi.getQuantity()));
                itemDto.setLineTotal(lineTotal);
                subtotal = subtotal.add(lineTotal);

                items.add(itemDto);
            }
        }

        dto.setItems(items);
        dto.setItemsCount(items.size());
        dto.setSubtotal(subtotal);
        dto.setTotal(order.getTotal());
        dto.setCurrency(currency);

        // Discount Applied - true if order has an associated discount
        boolean hasDiscount = order.getDiscountCode() != null;
        dto.setDiscountApplied(hasDiscount);

        // Discount (V1: simple string, only included when discountApplied=true)
        if (hasDiscount) {
            dto.setDiscount(order.getDiscountCode().getCode());
        }

        // Consistency Check - structured object with totalsMatch and delta
        BigDecimal delta = subtotal.subtract(order.getTotal()).abs();
        OrderDetailsV1DTO.ConsistencyCheck consistencyCheck = new OrderDetailsV1DTO.ConsistencyCheck(
            subtotal.compareTo(order.getTotal()) == 0,
            delta
        );
        dto.setConsistencyCheck(consistencyCheck);

        return dto;
    }

    /**
     * Build OrderDetailsV2DTO from Order entity
     */
    public OrderDetailsV2DTO buildOrderDetailsV2(Order order) {
        OrderDetailsV2DTO dto = new OrderDetailsV2DTO();

        dto.setOrderId(order.getOrderId());
        dto.setOrderDate(order.getOrderDate().toLocalDate().toString());
        dto.setStatus(order.getOrderStatus() != null ? order.getOrderStatus().getStatus() : "Unknown");
        dto.setPaymentMethod(order.getPaymentMethod());

        // Customer
        if (order.getCustomer() != null) {
            dto.setCustomer(buildCustomerDTO(order.getCustomer()));
        }

        // Items
        List<OrderItemDTO> items = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        if (order.getOrderItems() != null) {
            for (OrderItem oi : order.getOrderItems()) {
                OrderItemDTO itemDto = new OrderItemDTO();
                itemDto.setProductId(oi.getProduct().getProductId());
                itemDto.setProductName(oi.getProduct().getName());
                itemDto.setQuantity(oi.getQuantity());
                itemDto.setUnitPrice(oi.getPrice());

                BigDecimal lineTotal = oi.getPrice().multiply(new BigDecimal(oi.getQuantity()));
                itemDto.setLineTotal(lineTotal);
                subtotal = subtotal.add(lineTotal);

                items.add(itemDto);
            }
        }

        dto.setItems(items);
        dto.setItemsCount(items.size());
        dto.setSubtotal(subtotal);
        dto.setTotal(order.getTotal());
        dto.setCurrency(currency);

        // Discount Applied - true if order has an associated discount
        boolean hasDiscount = order.getDiscountCode() != null;
        dto.setDiscountApplied(hasDiscount);

        // Discount (V2: object structure, only included when discountApplied=true)
        if (hasDiscount) {
            OrderDetailsV2DTO.DiscountInfoDTO discountInfo = new OrderDetailsV2DTO.DiscountInfoDTO(
                order.getDiscountCode().getCode()
            );
            dto.setDiscount(discountInfo);
        }

        // Consistency Check - structured object with totalsMatch and delta
        BigDecimal delta = subtotal.subtract(order.getTotal()).abs();
        OrderDetailsV2DTO.ConsistencyCheck consistencyCheck = new OrderDetailsV2DTO.ConsistencyCheck(
            subtotal.compareTo(order.getTotal()) == 0,
            delta
        );
        dto.setConsistencyCheck(consistencyCheck);

        return dto;
    }

    /**
     * Build customer DTO with displayName (firstName + initial of lastName)
     */
    private OrderCustomerDTO buildCustomerDTO(Customer customer) {
        String displayName = customer.getFirstName();
        if (customer.getLastName() != null && !customer.getLastName().isEmpty()) {
            displayName += " " + customer.getLastName().charAt(0) + ".";
        }

        return new OrderCustomerDTO(
            customer.getCustomerId(),
            displayName,
            customer.getCity()
        );
    }

    /**
     * Create a new order with business rule validation
     */
    @Transactional
    public Order createOrder(CreateOrderRequestDTO request) {
        // 1. Validate customer exists (404 if not found)
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.getCustomerId()));

        // 1.1 Validate customer status - must be active
        if (customer.getStatus() == null || customer.getStatus() != Customer.Status.active) {
            throw new IllegalArgumentException("Customer account is not active. Status: " +
                (customer.getStatus() != null ? customer.getStatus() : "unknown"));
        }

        // 1.2 Validate payment method is not blank (extra safety check)
        if (request.getPaymentMethod() == null || request.getPaymentMethod().isBlank()) {
            throw new IllegalArgumentException("Payment method is required");
        }

        // 2. Validate discount code if provided
        DiscountCode discountCode = null;
        if (request.getDiscountCode() != null && !request.getDiscountCode().isBlank()) {
            discountCode = discountCodeRepository.findByCode(request.getDiscountCode())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid discount code: " + request.getDiscountCode()));

            // Check if discount is active
            if (!Boolean.TRUE.equals(discountCode.getActive())) {
                throw new IllegalArgumentException("Discount code is not active: " + request.getDiscountCode());
            }
        }

        // 3. Validate products and stock
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        for (CreateOrderRequestDTO.OrderItemRequestDTO itemReq : request.getItems()) {
            // Validate product ID is provided
            if (itemReq.getProductId() == null) {
                throw new IllegalArgumentException("Product ID is required for all items");
            }

            // Validate quantity
            if (itemReq.getQuantity() == null || itemReq.getQuantity() < 1) {
                throw new IllegalArgumentException("Quantity must be at least 1 for product ID: " + itemReq.getProductId());
            }

            // Find product (404 if not found)
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", itemReq.getProductId()));

            // Check if product is sellable - treat inactive/discontinued as not found (404)
            if (!Boolean.TRUE.equals(product.getIsActive())) {
                throw new ResourceNotFoundException(
                    String.format("Product is not available (inactive): %s (ID: %s)",
                        product.getName(), product.getProductId())
                );
            }
            if (Boolean.TRUE.equals(product.getDiscontinued())) {
                throw new ResourceNotFoundException(
                    String.format("Product is not available (discontinued): %s (ID: %s)",
                        product.getName(), product.getProductId())
                );
            }

            // Check stock availability (400 Bad Request - not a resource issue)
            if (product.getStockQuantity() == null || product.getStockQuantity() < itemReq.getQuantity()) {
                int available = product.getStockQuantity() != null ? product.getStockQuantity() : 0;
                throw new IllegalArgumentException("Insufficient stock for product: " + product.getName() +
                        " (Available: " + available + ", Requested: " + itemReq.getQuantity() + ")");
            }

            // Calculate line total
            BigDecimal price = product.getDiscountPrice() != null ? product.getDiscountPrice() : product.getPrice();
            if (price == null) {
                throw new IllegalArgumentException("Product price is not set for: " + product.getName());
            }

            BigDecimal lineTotal = price.multiply(new BigDecimal(itemReq.getQuantity()));
            total = total.add(lineTotal);

            // Create order item (will be added to order later)
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPrice(price);

            orderItems.add(orderItem);

            // Update stock
            product.setStockQuantity(product.getStockQuantity() - itemReq.getQuantity());
            productRepository.save(product);
        }

        // 4. Get default order status (pending)
        OrderStatus orderStatus = orderStatusRepository.findByStatusIgnoreCase("pending")
                .orElse(null);

        // 5. Create order
        Order order = new Order();
        order.setCustomer(customer);
        order.setOrderDate(LocalDateTime.now());
        order.setTotal(total);
        order.setPaymentMethod(request.getPaymentMethod());
        order.setOrderStatus(orderStatus);
        order.setDiscountCode(discountCode);

        // Save order first to get ID
        order = orderRepository.save(order);

        // Set order reference in items and save
        for (OrderItem item : orderItems) {
            item.setOrder(order);
        }
        order.setOrderItems(orderItems);

        return orderRepository.save(order);
    }
}

