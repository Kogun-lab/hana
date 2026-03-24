package org.example.hanacloud.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.hanacloud.order.entity.CartInfo;
import org.example.hanacloud.order.entity.OrderInfo;
import org.example.hanacloud.order.mapper.CartInfoMapper;
import org.example.hanacloud.order.mapper.OrderInfoMapper;
import org.example.hanacloud.order.service.OrderService;
import org.example.hanacloud.order.vo.CartItemResponse;
import org.example.hanacloud.order.vo.CartOverviewResponse;
import org.example.hanacloud.order.vo.OrderCard;
import org.example.hanacloud.order.vo.OrderDetailResponse;
import org.example.hanacloud.order.vo.OrderPageResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderInfoMapper orderInfoMapper;
    private final CartInfoMapper cartInfoMapper;

    @Override
    public OrderPageResponse pageOrders(Long userId, String status, Integer pageNo, Integer pageSize) {
        Page<OrderInfo> page = new Page<>(Math.max(pageNo, 1), Math.max(pageSize, 1));
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<OrderInfo>()
                .eq(userId != null, OrderInfo::getUserId, userId)
                .eq(StringUtils.hasText(status), OrderInfo::getOrderStatus, status)
                .orderByDesc(OrderInfo::getCreateTime)
                .orderByDesc(OrderInfo::getId);
        Page<OrderInfo> result = orderInfoMapper.selectPage(page, wrapper);
        List<OrderCard> records = result.getRecords().stream()
                .map(this::toOrderCard)
                .collect(Collectors.toList());
        OrderPageResponse response = new OrderPageResponse();
        response.setPageNo((int) result.getCurrent());
        response.setPageSize((int) result.getSize());
        response.setTotal(result.getTotal());
        response.setRecords(records);
        return response;
    }

    @Override
    public OrderDetailResponse getDetail(Long id) {
        OrderInfo orderInfo = orderInfoMapper.selectById(id);
        if (orderInfo == null) {
            throw new RuntimeException("订单不存在");
        }
        OrderDetailResponse response = new OrderDetailResponse();
        response.setId(orderInfo.getId());
        response.setUserId(orderInfo.getUserId());
        response.setConsignee(orderInfo.getConsignee());
        response.setConsigneeTel(orderInfo.getConsigneeTel());
        response.setTotalAmount(orderInfo.getTotalAmount());
        response.setOrderStatus(orderInfo.getOrderStatus());
        response.setProcessStatus(orderInfo.getProcessStatus());
        response.setPaymentWay(orderInfo.getPaymentWay());
        response.setDeliveryAddress(orderInfo.getDeliveryAddress());
        response.setOrderComment(orderInfo.getOrderComment());
        response.setTrackingNo(orderInfo.getTrackingNo());
        response.setCreateTime(orderInfo.getCreateTime());
        response.setExpireTime(orderInfo.getExpireTime());
        response.setImgUrl(orderInfo.getImgUrl());
        response.setOriginalTotalAmount(orderInfo.getOriginalTotalAmount());
        response.setActivityReduceAmount(orderInfo.getActivityReduceAmount());
        response.setCouponReduceAmount(orderInfo.getCouponReduceAmount());
        return response;
    }

    @Override
    public CartOverviewResponse getCartOverview(String userId) {
        if (!StringUtils.hasText(userId)) {
            throw new RuntimeException("userId 不能为空");
        }
        List<CartInfo> cartItems = cartInfoMapper.selectList(new LambdaQueryWrapper<CartInfo>()
                .eq(CartInfo::getUserId, userId)
                .orderByDesc(CartInfo::getId));
        List<CartItemResponse> items = cartItems.stream()
                .map(this::toCartItem)
                .collect(Collectors.toList());

        BigDecimal totalAmount = items.stream()
                .map(CartItemResponse::getLineAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal checkedAmount = items.stream()
                .filter(CartItemResponse::isChecked)
                .map(CartItemResponse::getLineAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        CartOverviewResponse response = new CartOverviewResponse();
        response.setUserId(userId);
        response.setItemCount(items.size());
        response.setCheckedItemCount((int) items.stream().filter(CartItemResponse::isChecked).count());
        response.setTotalAmount(totalAmount);
        response.setCheckedAmount(checkedAmount);
        response.setItems(items);
        return response;
    }

    private OrderCard toOrderCard(OrderInfo orderInfo) {
        OrderCard card = new OrderCard();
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

    private CartItemResponse toCartItem(CartInfo cartInfo) {
        CartItemResponse item = new CartItemResponse();
        item.setId(cartInfo.getId());
        item.setSkuId(cartInfo.getSkuId());
        item.setSkuName(cartInfo.getSkuName());
        item.setSkuNum(cartInfo.getSkuNum());
        item.setCartPrice(cartInfo.getCartPrice());
        item.setImgUrl(cartInfo.getImgUrl());
        item.setChecked(Objects.equals(cartInfo.getIsChecked(), 1));
        item.setOrdered(Objects.equals(cartInfo.getIsOrdered(), 1L));
        BigDecimal lineAmount = cartInfo.getCartPrice() == null || cartInfo.getSkuNum() == null
                ? BigDecimal.ZERO
                : cartInfo.getCartPrice().multiply(BigDecimal.valueOf(cartInfo.getSkuNum()));
        item.setLineAmount(lineAmount);
        return item;
    }
}
