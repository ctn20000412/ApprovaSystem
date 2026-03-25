package com.company.airsales.controller.receipt;

import com.company.airsales.common.model.ApiResponse;
import com.company.airsales.dto.receipt.CreateReceiptDTO;
import com.company.airsales.service.biz.ReceiptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/receipts")
@RequiredArgsConstructor
public class ReceiptController {

    private final ReceiptService receiptService;

    @PostMapping
    public ApiResponse<Long> create(@Valid @RequestBody CreateReceiptDTO dto,
                                    @RequestHeader("X-User-Id") Long currentUserId,
                                    @RequestHeader("X-User-Name") String currentUserName) {
        return ApiResponse.success(receiptService.createReceipt(dto, currentUserId, currentUserName));
    }
}
