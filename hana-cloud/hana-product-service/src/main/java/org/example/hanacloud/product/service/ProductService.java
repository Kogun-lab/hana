package org.example.hanacloud.product.service;

import java.util.List;
import org.example.hanacloud.product.vo.BrandOption;
import org.example.hanacloud.product.vo.ProductDetailResponse;
import org.example.hanacloud.product.vo.ProductPageResponse;

public interface ProductService {

    List<BrandOption> listBrands();

    ProductPageResponse pageProducts(String keyword, Long trademarkId, Integer sale, Integer pageNo, Integer pageSize);

    ProductDetailResponse getDetail(Long id);

    void updateSaleStatus(Long id, Integer isSale);
}
