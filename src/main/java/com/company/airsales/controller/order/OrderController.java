package com.company.airsales.controller.order;

import com.company.airsales.common.model.ApiResponse;
import com.company.airsales.common.model.PageResult;
import com.company.airsales.dto.order.ConfirmFinalOrderDTO;
import com.company.airsales.dto.order.OrderQueryDTO;
import com.company.airsales.service.biz.OrderService;
import com.company.airsales.vo.order.OrderDetailVO;
import com.company.airsales.vo.order.OrderListVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/confirm")
    public ApiResponse<Long> confirm(@Valid @RequestBody ConfirmFinalOrderDTO dto,
                                     @RequestHeader("X-User-Id") Long currentUserId,
                                     @RequestHeader("X-User-Name") String currentUserName) {
        return ApiResponse.success(orderService.confirmFinalOrder(dto, currentUserId, currentUserName));
    }

    @GetMapping
    public ApiResponse<PageResult<OrderListVO>> page(OrderQueryDTO query,
                                                     @RequestHeader("X-User-Id") Long currentUserId,
                                                     @RequestHeader(value = "X-Manager-View", defaultValue = "false") boolean managerView) {
        return ApiResponse.success(orderService.pageQuery(query, currentUserId, managerView));
    }

    @GetMapping("/{orderId}")
    public ApiResponse<OrderDetailVO> detail(@PathVariable Long orderId,
                                             @RequestHeader("X-User-Id") Long currentUserId,
                                             @RequestHeader(value = "X-Manager-View", defaultValue = "false") boolean managerView) {
        return ApiResponse.success(orderService.getDetail(orderId, currentUserId, managerView));
    }

    @PostMapping("/{orderId}/deduct-stock")
    public ApiResponse<Void> deductStock(@PathVariable Long orderId,
                                         @RequestHeader("X-User-Id") Long currentUserId) {
        orderService.deductStockByOrder(orderId, currentUserId);
        return ApiResponse.success();
    }
}
