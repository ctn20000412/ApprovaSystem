package com.company.airsales.controller.approval;

import com.company.airsales.common.model.ApiResponse;
import com.company.airsales.dto.approval.ApproveSaleRequestDTO;
import com.company.airsales.service.biz.ApprovalService;
import com.company.airsales.vo.approval.ApprovalRecordVO;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    @PostMapping("/requests/{requestId}")
    public ApiResponse<Void> approve(@PathVariable Long requestId,
                                     @Valid @RequestBody ApproveSaleRequestDTO dto,
                                     @RequestHeader("X-User-Id") Long currentUserId,
                                     @RequestHeader("X-User-Name") String currentUserName) {
        approvalService.approveRequest(requestId, dto, currentUserId, currentUserName);
        return ApiResponse.success();
    }

    @GetMapping("/requests/{requestId}")
    public ApiResponse<List<ApprovalRecordVO>> list(@PathVariable Long requestId,
                                                    @RequestHeader("X-User-Id") Long currentUserId,
                                                    @RequestHeader(value = "X-Manager-View", defaultValue = "false") boolean managerView) {
        return ApiResponse.success(approvalService.listByRequestId(requestId, currentUserId, managerView));
    }
}
