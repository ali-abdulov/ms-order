package com.ali.msorder.controller;

import com.ali.msorder.dto.CreateOrderRequest;
import com.ali.msorder.dto.OrderResponseDto;
import com.ali.msorder.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(CREATED)
    public OrderResponseDto createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }

    @GetMapping("/{id}")
    public OrderResponseDto findOrderById(@PathVariable Long id) {
        return orderService.findOrderById(id);
    }

    @GetMapping
    public Page<OrderResponseDto> findAllOrders(@PageableDefault(size = 10) Pageable pageable) {
        return orderService.findAllOrders(pageable);
    }

    @PatchMapping("/{id}/pickup")
    public OrderResponseDto pickUpOrder(@PathVariable Long id) {
        return orderService.pickUpOrder(id);
    }

    @PatchMapping("/{id}/deliver")
    public OrderResponseDto deliverOrder(@PathVariable Long id) {
        return orderService.deliverOrder(id);
    }
}