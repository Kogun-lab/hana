package org.example.hanacloud.order.vo;

import java.util.List;
import lombok.Data;

@Data
public class OrderPageResponse {

    private Integer pageNo;
    private Integer pageSize;
    private Long total;
    private List<OrderCard> records;
}
