package com.happytails.springserver.service;

import com.happytails.springserver.dto.OrderDTO;
import com.happytails.springserver.enums.OrderStatus;
import com.happytails.springserver.mapper.OrderMapperImpl;
import com.happytails.springserver.models.Order;
import com.happytails.springserver.repository.OrderRepository;
import com.happytails.springserver.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final UsersRepository usersRepository;
    private final OrderRepository orderRepository;
    private final OrderMapperImpl orderMapper;
    public List<OrderDTO> getAllOrders(String username) {
        var customer = usersRepository.findByUsername(username).getCustomer();
        return customer
                .getOrderList()
                .stream()
                .map(orderMapper::orderToDto)
                .collect(Collectors.toList());
    }

    public OrderDTO createOrder(OrderDTO orderDTO) {
        var order = orderRepository.save(orderMapper.dtoToOrder(orderDTO));
        return orderMapper.orderToDto(order);
    }

    public OrderDTO cancelOrder(OrderDTO orderDTO) {
        var order = orderMapper.dtoToOrder(orderDTO);
        order.setOrderStatus(OrderStatus.Cancelled);
        orderRepository.save(order);
        return orderMapper.orderToDto(order);
    }

    public OrderDTO updateOrder(OrderDTO orderDTO) {
        var order = orderMapper.dtoToOrder(orderDTO);
        return orderMapper.orderToDto(orderRepository.save(order));
    }
}
