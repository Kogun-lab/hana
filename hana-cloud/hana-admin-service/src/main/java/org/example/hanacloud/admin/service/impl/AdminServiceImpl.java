package org.example.hanacloud.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.hanacloud.admin.entity.AdminOrderInfo;
import org.example.hanacloud.admin.entity.AdminSkuInfo;
import org.example.hanacloud.admin.entity.AdminTrademark;
import org.example.hanacloud.admin.entity.AdminUser;
import org.example.hanacloud.admin.mapper.AdminOrderInfoMapper;
import org.example.hanacloud.admin.mapper.AdminSkuInfoMapper;
import org.example.hanacloud.admin.mapper.AdminTrademarkMapper;
import org.example.hanacloud.admin.mapper.AdminUserMapper;
import org.example.hanacloud.admin.service.AdminService;
import org.example.hanacloud.admin.vo.AdminDashboardResponse;
import org.example.hanacloud.admin.vo.AdminOrderCard;
import org.example.hanacloud.admin.vo.AdminOrderPageResponse;
import org.example.hanacloud.admin.vo.AdminProductCard;
import org.example.hanacloud.admin.vo.AdminProductPageResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminSkuInfoMapper adminSkuInfoMapper;
    private final AdminTrademarkMapper adminTrademarkMapper;
    private final AdminOrderInfoMapper adminOrderInfoMapper;
    private final AdminUserMapper adminUserMapper;

    @Override
    public AdminDashboardResponse getDashboard() {
        long totalUsers = adminUserMapper.selectCount(null);
        long totalProducts = adminSkuInfoMapper.selectCount(null);
        long onSaleProducts = adminSkuInfoMapper.selectCount(new LambdaQueryWrapper<AdminSkuInfo>()
                .eq(AdminSkuInfo::getIsSale, 1));
        long totalOrders = adminOrderInfoMapper.selectCount(null);
        long paidOrders = adminOrderInfoMapper.selectCount(new LambdaQueryWrapper<AdminOrderInfo>()
                .in(AdminOrderInfo::getOrderStatus, "1002", "1003", "1004", "1005", "已支付", "已完成"));
        List<AdminOrderInfo> latestOrders = adminOrderInfoMapper.selectList(new LambdaQueryWrapper<AdminOrderInfo>()
                .orderByDesc(AdminOrderInfo::getCreateTime)
                .last("limit 20"));
        BigDecimal gmV = latestOrders.stream()
                .map(AdminOrderInfo::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        AdminDashboardResponse response = new AdminDashboardResponse();
        response.setTotalUsers(totalUsers);
        response.setTotalProducts(totalProducts);
        response.setOnSaleProducts(onSaleProducts);
        response.setTotalOrders(totalOrders);
        response.setPaidOrders(paidOrders);
        response.setRecentOrderAmount(gmV);
        return response;
    }

    @Override
    public AdminProductPageResponse pageProducts(String keyword, Long trademarkId, Integer sale, Integer pageNo, Integer pageSize) {
        Page<AdminSkuInfo> page = new Page<>(Math.max(pageNo, 1), Math.max(pageSize, 1));
        LambdaQueryWrapper<AdminSkuInfo> wrapper = new LambdaQueryWrapper<AdminSkuInfo>()
                .like(StringUtils.hasText(keyword), AdminSkuInfo::getSkuName, keyword)
                .eq(trademarkId != null, AdminSkuInfo::getTmId, trademarkId)
                .eq(sale != null, AdminSkuInfo::getIsSale, sale)
                .orderByDesc(AdminSkuInfo::getId);
        Page<AdminSkuInfo> result = adminSkuInfoMapper.selectPage(page, wrapper);
        List<AdminProductCard> records = result.getRecords().stream()
                .map(this::toProductCard)
                .collect(Collectors.toList());
        AdminProductPageResponse response = new AdminProductPageResponse();
        response.setPageNo((int) result.getCurrent());
        response.setPageSize((int) result.getSize());
        response.setTotal(result.getTotal());
        response.setRecords(records);
        return response;
    }

    @Override
    public AdminOrderPageResponse pageOrders(Long userId, String status, Integer pageNo, Integer pageSize) {
        Page<AdminOrderInfo> page = new Page<>(Math.max(pageNo, 1), Math.max(pageSize, 1));
        LambdaQueryWrapper<AdminOrderInfo> wrapper = new LambdaQueryWrapper<AdminOrderInfo>()
                .eq(userId != null, AdminOrderInfo::getUserId, userId)
                .eq(StringUtils.hasText(status), AdminOrderInfo::getOrderStatus, status)
                .orderByDesc(AdminOrderInfo::getCreateTime)
                .orderByDesc(AdminOrderInfo::getId);
        Page<AdminOrderInfo> result = adminOrderInfoMapper.selectPage(page, wrapper);
        List<AdminOrderCard> records = result.getRecords().stream()
                .map(this::toOrderCard)
                .collect(Collectors.toList());
        AdminOrderPageResponse response = new AdminOrderPageResponse();
        response.setPageNo((int) result.getCurrent());
        response.setPageSize((int) result.getSize());
        response.setTotal(result.getTotal());
        response.setRecords(records);
        return response;
    }

    @Override
    public void updateSaleStatus(Long id, Integer isSale) {
        if (!Objects.equals(isSale, 0) && !Objects.equals(isSale, 1)) {
            throw new RuntimeException("isSale 只能为 0 或 1");
        }
        AdminSkuInfo skuInfo = adminSkuInfoMapper.selectById(id);
        if (skuInfo == null) {
            throw new RuntimeException("商品不存在");
        }
        skuInfo.setIsSale(isSale);
        adminSkuInfoMapper.updateById(skuInfo);
    }

    private AdminProductCard toProductCard(AdminSkuInfo skuInfo) {
        AdminTrademark trademark = adminTrademarkMapper.selectById(skuInfo.getTmId());
        AdminProductCard card = new AdminProductCard();
        card.setId(skuInfo.getId());
        card.setSkuName(skuInfo.getSkuName());
        card.setPrice(skuInfo.getPrice());
        card.setTrademarkName(trademark == null ? null : trademark.getTmName());
        card.setDefaultImage(skuInfo.getSkuDefaultImg());
        card.setSale(Objects.equals(skuInfo.getIsSale(), 1));
        card.setCreateTime(skuInfo.getCreateTime());
        return card;
    }

    private AdminOrderCard toOrderCard(AdminOrderInfo orderInfo) {
        AdminOrderCard card = new AdminOrderCard();
        card.setId(orderInfo.getId());
        card.setUserId(orderInfo.getUserId());
        card.setConsignee(orderInfo.getConsignee());
        card.setTotalAmount(orderInfo.getTotalAmount());
        card.setOrderStatus(orderInfo.getOrderStatus());
        card.setProcessStatus(orderInfo.getProcessStatus());
        card.setPaymentWay(orderInfo.getPaymentWay());
        card.setCreateTime(orderInfo.getCreateTime());
        return card;
    }
}
