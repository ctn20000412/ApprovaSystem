package com.company.airsales.service.impl.biz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.airsales.common.exception.BizException;
import com.company.airsales.dto.approval.ApprovalItemDTO;
import com.company.airsales.dto.approval.ApproveSaleRequestDTO;
import com.company.airsales.entity.biz.BizRequestApproval;
import com.company.airsales.entity.biz.BizSaleRequest;
import com.company.airsales.entity.biz.BizSaleRequestItem;
import com.company.airsales.enums.ApprovalStatusEnum;
import com.company.airsales.enums.RequestStatusEnum;
import com.company.airsales.mapper.biz.BizRequestApprovalMapper;
import com.company.airsales.mapper.biz.BizSaleRequestItemMapper;
import com.company.airsales.mapper.biz.BizSaleRequestMapper;
import com.company.airsales.service.biz.ApprovalService;
import com.company.airsales.vo.approval.ApprovalRecordVO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ApprovalServiceImpl implements ApprovalService {

    private final BizSaleRequestMapper saleRequestMapper;
    private final BizSaleRequestItemMapper requestItemMapper;
    private final BizRequestApprovalMapper approvalMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveRequest(Long requestId, ApproveSaleRequestDTO dto, Long currentUserId, String currentUserName) {
        BizSaleRequest request = saleRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BizException("REQUEST_NOT_FOUND", "申请单不存在");
        }
        if (!RequestStatusEnum.PENDING_APPROVAL.getCode().equals(request.getRequestStatus())) {
            throw new BizException("INVALID_STATUS", "当前申请状态不允许审核");
        }
        List<BizSaleRequestItem> requestItems = requestItemMapper.selectList(new LambdaQueryWrapper<BizSaleRequestItem>()
            .eq(BizSaleRequestItem::getRequestId, requestId));
        if (requestItems.isEmpty()) {
            throw new BizException("EMPTY_ITEMS", "申请明细不能为空");
        }
        Map<Long, BizSaleRequestItem> itemMap = requestItems.stream()
            .collect(Collectors.toMap(BizSaleRequestItem::getId, item -> item));

        BigDecimal approvedTotal = BigDecimal.ZERO;
        boolean hasPriceAdjust = false;
        boolean hasQtyAdjust = false;
        for (ApprovalItemDTO itemDTO : dto.getItems()) {
            BizSaleRequestItem requestItem = itemMap.get(itemDTO.getRequestItemId());
            if (requestItem == null) {
                throw new BizException("REQUEST_ITEM_NOT_FOUND", "审核明细中存在无效申请行");
            }
            approvedTotal = approvedTotal.add(itemDTO.getApprovedQty().multiply(itemDTO.getApprovedPrice()));
            if (requestItem.getApplyPrice().compareTo(itemDTO.getApprovedPrice()) != 0) {
                hasPriceAdjust = true;
            }
            if (requestItem.getApplyQty().compareTo(itemDTO.getApprovedQty()) != 0) {
                hasQtyAdjust = true;
            }
        }

        Long currentMaxRound = approvalMapper.selectList(new LambdaQueryWrapper<BizRequestApproval>()
                .eq(BizRequestApproval::getRequestId, requestId))
            .stream()
            .map(BizRequestApproval::getApprovalRound)
            .max(Integer::compareTo)
            .map(Integer::longValue)
            .orElse(0L);

        BizRequestApproval approval = new BizRequestApproval();
        approval.setRequestId(requestId);
        approval.setApprovalRound(currentMaxRound.intValue() + 1);
        approval.setApproverId(currentUserId);
        approval.setApproverName(currentUserName);
        approval.setApprovalType(dto.getApprovalType());
        approval.setApprovalComment(dto.getApprovalComment());
        approval.setBeforeTotalAmount(request.getTotalRequestAmount());
        approval.setApprovedTotalAmount(approvedTotal);
        approval.setApprovedTime(LocalDateTime.now());
        approval.setHasPriceAdjust(hasPriceAdjust ? 1 : 0);
        approval.setHasQtyAdjust(hasQtyAdjust ? 1 : 0);

        if (ApprovalStatusEnum.REJECTED.getCode().equals(dto.getApprovalType())) {
            approval.setApprovalStatus(ApprovalStatusEnum.REJECTED.getCode());
            request.setRequestStatus(RequestStatusEnum.REJECTED.getCode());
            request.setApprovalStatus(ApprovalStatusEnum.REJECTED.getCode());
        } else if (ApprovalStatusEnum.RETURNED.getCode().equals(dto.getApprovalType())) {
            approval.setApprovalStatus(ApprovalStatusEnum.RETURNED.getCode());
            request.setRequestStatus(RequestStatusEnum.RETURNED.getCode());
            request.setApprovalStatus(ApprovalStatusEnum.RETURNED.getCode());
        } else {
            approval.setApprovalStatus(hasPriceAdjust || hasQtyAdjust
                ? ApprovalStatusEnum.APPROVED_WITH_ADJUSTMENT.getCode()
                : ApprovalStatusEnum.APPROVED.getCode());
            request.setRequestStatus(RequestStatusEnum.PENDING_ORDER_CONFIRM.getCode());
            request.setApprovalStatus(approval.getApprovalStatus());
        }
        request.setApprovedTime(LocalDateTime.now());
        approvalMapper.insert(approval);
        saleRequestMapper.updateById(request);
    }

    @Override
    public List<ApprovalRecordVO> listByRequestId(Long requestId, Long currentUserId, boolean managerView) {
        BizSaleRequest request = saleRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BizException("REQUEST_NOT_FOUND", "申请单不存在");
        }
        if (!managerView && !request.getSalesUserId().equals(currentUserId)) {
            throw new BizException("NO_PERMISSION", "无权查看他人审核记录");
        }
        return approvalMapper.selectList(new LambdaQueryWrapper<BizRequestApproval>()
                .eq(BizRequestApproval::getRequestId, requestId)
                .orderByAsc(BizRequestApproval::getApprovalRound))
            .stream()
            .map(approval -> {
                ApprovalRecordVO vo = new ApprovalRecordVO();
                vo.setApprovalId(approval.getId());
                vo.setApprovalRound(approval.getApprovalRound());
                vo.setApproverId(approval.getApproverId());
                vo.setApproverName(approval.getApproverName());
                vo.setApprovalStatus(approval.getApprovalStatus());
                vo.setApprovalComment(approval.getApprovalComment());
                vo.setBeforeTotalAmount(approval.getBeforeTotalAmount());
                vo.setApprovedTotalAmount(approval.getApprovedTotalAmount());
                vo.setApprovedTime(approval.getApprovedTime());
                return vo;
            })
            .collect(Collectors.toList());
    }
}
