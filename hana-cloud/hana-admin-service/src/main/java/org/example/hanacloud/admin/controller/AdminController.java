package org.example.hanacloud.admin.controller;

import lombok.RequiredArgsConstructor;
import org.example.hanacloud.admin.service.AdminService;
import org.example.hanacloud.admin.vo.AdminDashboardResponse;
import org.example.hanacloud.admin.vo.AdminOrderPageResponse;
import org.example.hanacloud.admin.vo.AdminProductPageResponse;
import org.example.hanacloud.common.model.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("UP");
    }

    @GetMapping("/dashboard")
    public Result<AdminDashboardResponse> dashboard() {
        return Result.success(adminService.getDashboard());
    }

    @GetMapping("/products")
    public Result<AdminProductPageResponse> products(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "tmId", required = false) Long trademarkId,
            @RequestParam(value = "sale", required = false) Integer sale,
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(adminService.pageProducts(keyword, trademarkId, sale, pageNo, pageSize));
    }

    @GetMapping("/orders")
    public Result<AdminOrderPageResponse> orders(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(adminService.pageOrders(userId, status, pageNo, pageSize));
    }

    @PostMapping("/products/{id}/sale")
    public Result<Void> updateSaleStatus(@PathVariable("id") Long id, @RequestParam("isSale") Integer isSale) {
        adminService.updateSaleStatus(id, isSale);
        return Result.success();
    }
}
