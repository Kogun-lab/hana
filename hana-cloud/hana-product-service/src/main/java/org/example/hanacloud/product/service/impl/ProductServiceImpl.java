package org.example.hanacloud.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.example.hanacloud.product.entity.BaseTrademark;
import org.example.hanacloud.product.entity.SkuInfo;
import org.example.hanacloud.product.mapper.BaseTrademarkMapper;
import org.example.hanacloud.product.mapper.SkuInfoMapper;
import org.example.hanacloud.product.service.ProductService;
import org.example.hanacloud.product.vo.BrandOption;
import org.example.hanacloud.product.vo.ProductCard;
import org.example.hanacloud.product.vo.ProductDetailResponse;
import org.example.hanacloud.product.vo.ProductPageResponse;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final SkuInfoMapper skuInfoMapper;
    private final BaseTrademarkMapper baseTrademarkMapper;

    @Override
    public List<BrandOption> listBrands() {
        return baseTrademarkMapper.selectList(new LambdaQueryWrapper<BaseTrademark>().orderByAsc(BaseTrademark::getId))
                .stream()
                .map(item -> new BrandOption(item.getId(), item.getTmName(), item.getLogoUrl()))
                .collect(Collectors.toList());
    }

    @Override
    public ProductPageResponse pageProducts(String keyword, Long trademarkId, Integer sale, Integer pageNo, Integer pageSize) {
        Page<SkuInfo> page = new Page<>(Math.max(pageNo, 1), Math.max(pageSize, 1));
        LambdaQueryWrapper<SkuInfo> wrapper = new LambdaQueryWrapper<SkuInfo>()
                .like(StringUtils.hasText(keyword), SkuInfo::getSkuName, keyword)
                .eq(trademarkId != null, SkuInfo::getTmId, trademarkId)
                .eq(sale != null, SkuInfo::getIsSale, sale)
                .orderByDesc(SkuInfo::getId);
        Page<SkuInfo> result = skuInfoMapper.selectPage(page, wrapper);
        List<ProductCard> records = result.getRecords().stream()
                .map(this::toProductCard)
                .collect(Collectors.toList());
        ProductPageResponse response = new ProductPageResponse();
        response.setPageNo((int) result.getCurrent());
        response.setPageSize((int) result.getSize());
        response.setTotal(result.getTotal());
        response.setRecords(records);
        return response;
    }

    @Override
    public ProductDetailResponse getDetail(Long id) {
        SkuInfo skuInfo = skuInfoMapper.selectById(id);
        if (skuInfo == null) {
            throw new RuntimeException("商品不存在");
        }
        BaseTrademark trademark = baseTrademarkMapper.selectById(skuInfo.getTmId());
        ProductDetailResponse response = new ProductDetailResponse();
        response.setId(skuInfo.getId());
        response.setSkuName(skuInfo.getSkuName());
        response.setSkuDesc(skuInfo.getSkuDesc());
        response.setPrice(skuInfo.getPrice());
        response.setWeight(skuInfo.getWeight());
        response.setTrademarkId(skuInfo.getTmId());
        response.setTrademarkName(trademark == null ? null : trademark.getTmName());
        response.setCategory3Id(skuInfo.getCategory3Id());
        response.setDefaultImage(skuInfo.getSkuDefaultImg());
        response.setSale(Objects.equals(skuInfo.getIsSale(), 1));
        return response;
    }

    @Override
    public void updateSaleStatus(Long id, Integer isSale) {
        if (!Objects.equals(isSale, 0) && !Objects.equals(isSale, 1)) {
            throw new RuntimeException("isSale 只能为 0 或 1");
        }
        SkuInfo skuInfo = skuInfoMapper.selectById(id);
        if (skuInfo == null) {
            throw new RuntimeException("商品不存在");
        }
        skuInfo.setIsSale(isSale);
        skuInfoMapper.updateById(skuInfo);
    }

    private ProductCard toProductCard(SkuInfo skuInfo) {
        BaseTrademark trademark = baseTrademarkMapper.selectById(skuInfo.getTmId());
        ProductCard card = new ProductCard();
        card.setId(skuInfo.getId());
        card.setSkuName(skuInfo.getSkuName());
        card.setPrice(skuInfo.getPrice());
        card.setTrademarkName(trademark == null ? null : trademark.getTmName());
        card.setDefaultImage(skuInfo.getSkuDefaultImg());
        card.setSale(Objects.equals(skuInfo.getIsSale(), 1));
        return card;
    }
}
