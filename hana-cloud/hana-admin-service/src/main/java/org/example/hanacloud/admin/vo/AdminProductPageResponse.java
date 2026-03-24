package org.example.hanacloud.admin.vo;

import java.util.List;
import lombok.Data;

@Data
public class AdminProductPageResponse {

    private Integer pageNo;
    private Integer pageSize;
    private Long total;
    private List<AdminProductCard> records;
}
