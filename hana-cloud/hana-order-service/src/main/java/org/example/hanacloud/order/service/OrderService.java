package org.example.hanacloud.order.service;

import org.example.hanacloud.order.vo.CartOverviewResponse;
import org.example.hanacloud.order.vo.OrderDetailResponse;
import org.example.hanacloud.order.vo.OrderPageResponse;

public interface OrderService {

    OrderPageResponse pageOrders(Long userId, String status, Integer pageNo, Integer pageSize);

    OrderDetailResponse getDetail(Long id);

    CartOverviewResponse getCartOverview(String userId);
}
