package pettopia.api.com.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import pettopia.api.com.dtos.*;
import pettopia.api.com.entities.Order;
import pettopia.api.com.exceptions.ResourceNotFoundException;
import pettopia.api.com.services.OrderService;

import java.util.ArrayList;
import java.util.List;

/**
 * Controller for Order Management API
 * Uses Dependency Injection - Spring's IoC container injects OrderService
 * Implements media-type versioning and HATEOAS
 */
@RestController
@RequestMapping("/api/orders")
@Validated
public class OrderController {

    private final OrderService orderService;

    /**
     * Constructor injection (following Dependency Injection pattern)
     * Spring automatically resolves and injects OrderService
     */
    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * GET /api/orders/{orderId}
     * Version 1: application/vnd.pettopia.v1+json
     * Returns order details with V1 discount structure (flat string)
     */
    @GetMapping(
            value = "/{orderId}",
            produces = "application/vnd.pettopia.v1+json"
    )
    public ResponseEntity<OrderDetailsV1DTO> getOrderDetailsV1(@PathVariable Integer orderId) {
        Order order = orderService.getOrderById(orderId);

        if (order == null) {
            throw new ResourceNotFoundException("Order", orderId);
        }

        OrderDetailsV1DTO dto = orderService.buildOrderDetailsV1(order);

        // Add HATEOAS links
        dto.setLinks(buildHateoasLinks(orderId));

        return ResponseEntity.ok(dto);
    }

    /**
     * GET /api/orders/{orderId}
     * Version 2: application/vnd.pettopia.v2+json (DEFAULT)
     * Returns order details with V2 discount structure (object)
     */
    @GetMapping(
            value = "/{orderId}",
            produces = {"application/vnd.pettopia.v2+json", "application/json"}
    )
    public ResponseEntity<OrderDetailsV2DTO> getOrderDetailsV2(@PathVariable Integer orderId) {
        Order order = orderService.getOrderById(orderId);

        if (order == null) {
            throw new ResourceNotFoundException("Order", orderId);
        }

        OrderDetailsV2DTO dto = orderService.buildOrderDetailsV2(order);

        // Add HATEOAS links
        dto.setLinks(buildHateoasLinks(orderId));

        return ResponseEntity.ok(dto);
    }

    /**
     * POST /api/orders
     * Creates a new order with business rule validation
     *
     * Business Rules Validated:
     * - Customer must exist and be active
     * - Payment method is required
     * - At least one item is required
     * - All products must exist
     * - Products must be active and not discontinued
     * - Sufficient stock must be available
     * - Discount code (if provided) must be valid and active
     *
     * @return 201 Created - Full V2 order representation (same structure as GET /api/orders/{orderId})
     * @return 400 Bad Request - Validation error or business rule violation
     */
    @PostMapping(
            produces = "application/json",
            consumes = "application/json"
    )
    public ResponseEntity<OrderDetailsV2DTO> createOrder(@Valid @RequestBody CreateOrderRequestDTO request) {
        // Create the order
        Order order = orderService.createOrder(request);

        // Retrieve the full order with all related data
        Order fullOrder = orderService.getOrderById(order.getOrderId());

        // Build V2 representation (same structure as GET endpoint)
        OrderDetailsV2DTO response = orderService.buildOrderDetailsV2(fullOrder);

        // Add apiVersion
        response.setApiVersion("v2");

        // Add HATEOAS links
        response.setLinks(buildHateoasLinks(order.getOrderId()));

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Build HATEOAS links for order operations
     */
    private List<HateoasLink> buildHateoasLinks(Integer orderId) {
        List<HateoasLink> links = new ArrayList<>();

        // Self link
        links.add(new HateoasLink(
            "self",
            "/api/orders/" + orderId,
            "GET"
        ));

        // Create order link (discoverable action)
        links.add(new HateoasLink(
            "create-order",
            "/api/orders",
            "POST"
        ));

        // All orders link
        links.add(new HateoasLink(
            "all-orders",
            "/api/orders",
            "GET"
        ));

        return links;
    }
}

