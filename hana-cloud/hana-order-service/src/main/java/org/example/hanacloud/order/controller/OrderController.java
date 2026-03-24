package org.example.hanacloud.order.controller;

import lombok.RequiredArgsConstructor;
import org.example.hanacloud.common.model.Result;
import org.example.hanacloud.order.service.OrderService;
import org.example.hanacloud.order.vo.CartOverviewResponse;
import org.example.hanacloud.order.vo.OrderDetailResponse;
import org.example.hanacloud.order.vo.OrderPageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("UP");
    }

    @GetMapping("/list")
    public Result<OrderPageResponse> list(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(orderService.pageOrders(userId, status, pageNo, pageSize));
    }

    @GetMapping("/{id}")
    public Result<OrderDetailResponse> detail(@PathVariable("id") Long id) {
        return Result.success(orderService.getDetail(id));
    }

    @GetMapping("/cart/overview")
    public Result<CartOverviewResponse> cartOverview(@RequestParam("userId") String userId) {
        return Result.success(orderService.getCartOverview(userId));
    }
}
