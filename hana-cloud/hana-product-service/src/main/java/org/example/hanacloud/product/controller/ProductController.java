package org.example.hanacloud.product.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.hanacloud.common.model.Result;
import org.example.hanacloud.product.service.ProductService;
import org.example.hanacloud.product.vo.BrandOption;
import org.example.hanacloud.product.vo.ProductDetailResponse;
import org.example.hanacloud.product.vo.ProductPageResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("UP");
    }

    @GetMapping("/brands")
    public Result<List<BrandOption>> brands() {
        return Result.success(productService.listBrands());
    }

    @GetMapping("/list")
    public Result<ProductPageResponse> list(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "tmId", required = false) Long trademarkId,
            @RequestParam(value = "sale", required = false) Integer sale,
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(productService.pageProducts(keyword, trademarkId, sale, pageNo, pageSize));
    }

    @GetMapping("/{id}")
    public Result<ProductDetailResponse> detail(@PathVariable("id") Long id) {
        return Result.success(productService.getDetail(id));
    }

    @PostMapping("/{id}/sale")
    public Result<Void> updateSaleStatus(@PathVariable("id") Long id, @RequestParam("isSale") Integer isSale) {
        productService.updateSaleStatus(id, isSale);
        return Result.success();
    }
}
