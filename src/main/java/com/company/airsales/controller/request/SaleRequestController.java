package com.company.airsales.controller.request;

import com.company.airsales.common.model.ApiResponse;
import com.company.airsales.dto.request.CreateSaleRequestDTO;
import com.company.airsales.dto.request.SubmitSaleRequestDTO;
import com.company.airsales.service.biz.SaleRequestService;
import com.company.airsales.vo.request.SaleRequestDetailVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sale-requests")
@RequiredArgsConstructor
public class SaleRequestController {

    private final SaleRequestService saleRequestService;

    @PostMapping
    public ApiResponse<Long> create(@Valid @RequestBody CreateSaleRequestDTO dto,
                                    @RequestHeader("X-User-Id") Long currentUserId) {
        return ApiResponse.success(saleRequestService.createSaleRequest(dto, currentUserId));
    }

    @PostMapping("/{requestId}/submit")
    public ApiResponse<Void> submit(@PathVariable Long requestId,
                                    @Valid @RequestBody SubmitSaleRequestDTO dto,
                                    @RequestHeader("X-User-Id") Long currentUserId) {
        saleRequestService.submitForApproval(requestId, dto, currentUserId);
        return ApiResponse.success();
    }

    @GetMapping("/{requestId}")
    public ApiResponse<SaleRequestDetailVO> detail(@PathVariable Long requestId,
                                                   @RequestHeader("X-User-Id") Long currentUserId,
                                                   @RequestHeader(value = "X-Manager-View", defaultValue = "false") boolean managerView) {
        return ApiResponse.success(saleRequestService.getDetail(requestId, currentUserId, managerView));
    }

    @PutMapping("/{requestId}/draft")
    public ApiResponse<Void> saveDraft(@PathVariable Long requestId,
                                       @Valid @RequestBody CreateSaleRequestDTO dto,
                                       @RequestHeader("X-User-Id") Long currentUserId) {
        saleRequestService.getDetail(requestId, currentUserId, false);
        return ApiResponse.success();
    }
}
