package com.codewithmosh.store.services;

import com.codewithmosh.store.auth.AuthService;
import com.codewithmosh.store.orders.OrderDto;
import com.codewithmosh.store.orders.OrderNotFoundException;
import com.codewithmosh.store.orders.OrderMapper;
import com.codewithmosh.store.orders.OrderRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class OrderService {
    private AuthService authService;
    private OrderRepository orderRepository;
    private OrderMapper orderMapper;

    public OrderDto getOrder(Long orderId) {
        var order = orderRepository.getOrderWithItems(orderId).orElseThrow(OrderNotFoundException::new);

        /*If order belongs to another user, return 403 Forbidden*/
        var user = authService.getCurrentUser();
        // if order is not placed by current user
        if(!order.isplaceBy(user)) {
            throw new AccessDeniedException("You are not allowed to access this order");
        }

        return orderMapper.toDto(order);
    }

    public List<OrderDto> getAllOrders() {
        var user = authService.getCurrentUser(); // find the current authenticated user
        var orders = orderRepository.getOrdersByCustomer(user); // get all orders
        return orders.stream().map(orderMapper::toDto).toList(); // map each order to an orderDto, convert to list and return it  to controller

    }
}
