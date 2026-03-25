package com.company.airsales.service.biz;

import com.company.airsales.dto.request.CreateSaleRequestDTO;
import com.company.airsales.dto.request.SubmitSaleRequestDTO;
import com.company.airsales.vo.request.SaleRequestDetailVO;

public interface SaleRequestService {

    Long createSaleRequest(CreateSaleRequestDTO dto, Long currentUserId);

    void submitForApproval(Long requestId, SubmitSaleRequestDTO dto, Long currentUserId);

    SaleRequestDetailVO getDetail(Long requestId, Long currentUserId, boolean managerView);
}
