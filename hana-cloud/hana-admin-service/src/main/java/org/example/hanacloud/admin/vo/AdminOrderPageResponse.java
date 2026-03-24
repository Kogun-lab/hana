package org.example.hanacloud.admin.vo;

import java.util.List;
import lombok.Data;

@Data
public class AdminOrderPageResponse {

    private Integer pageNo;
    private Integer pageSize;
    private Long total;
    private List<AdminOrderCard> records;
}
