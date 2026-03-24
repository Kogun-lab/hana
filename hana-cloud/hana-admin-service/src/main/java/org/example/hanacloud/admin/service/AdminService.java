package org.example.hanacloud.admin.service;

import org.example.hanacloud.admin.vo.AdminDashboardResponse;
import org.example.hanacloud.admin.vo.AdminOrderPageResponse;
import org.example.hanacloud.admin.vo.AdminProductPageResponse;

public interface AdminService {

    AdminDashboardResponse getDashboard();

    AdminProductPageResponse pageProducts(String keyword, Long trademarkId, Integer sale, Integer pageNo, Integer pageSize);

    AdminOrderPageResponse pageOrders(Long userId, String status, Integer pageNo, Integer pageSize);

    void updateSaleStatus(Long id, Integer isSale);
}
