package com.company.airsales.service.biz;

import com.company.airsales.dto.approval.ApproveSaleRequestDTO;
import com.company.airsales.vo.approval.ApprovalRecordVO;
import java.util.List;

public interface ApprovalService {

    void approveRequest(Long requestId, ApproveSaleRequestDTO dto, Long currentUserId, String currentUserName);

    List<ApprovalRecordVO> listByRequestId(Long requestId, Long currentUserId, boolean managerView);
}
