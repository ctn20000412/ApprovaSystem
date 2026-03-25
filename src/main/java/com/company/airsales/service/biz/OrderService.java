package com.company.airsales.service.biz;

import com.company.airsales.common.model.PageResult;
import com.company.airsales.dto.order.ConfirmFinalOrderDTO;
import com.company.airsales.dto.order.OrderQueryDTO;
import com.company.airsales.vo.order.OrderDetailVO;
import com.company.airsales.vo.order.OrderListVO;

public interface OrderService {

    Long confirmFinalOrder(ConfirmFinalOrderDTO dto, Long currentUserId, String currentUserName);

    void deductStockByOrder(Long orderId, Long operatorId);

    PageResult<OrderListVO> pageQuery(OrderQueryDTO query, Long currentUserId, boolean managerView);

    OrderDetailVO getDetail(Long orderId, Long currentUserId, boolean managerView);
}
