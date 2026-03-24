package org.example.hanacloud.product.vo;

import java.util.List;
import lombok.Data;

@Data
public class ProductPageResponse {

    private Integer pageNo;
    private Integer pageSize;
    private Long total;
    private List<ProductCard> records;
}
