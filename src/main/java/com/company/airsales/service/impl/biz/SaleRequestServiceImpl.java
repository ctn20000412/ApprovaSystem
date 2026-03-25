package com.company.airsales.service.impl.biz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.airsales.common.exception.BizException;
import com.company.airsales.dto.request.CreateSaleRequestDTO;
import com.company.airsales.dto.request.SaleRequestItemDTO;
import com.company.airsales.dto.request.SubmitSaleRequestDTO;
import com.company.airsales.entity.biz.BizRequestApproval;
import com.company.airsales.entity.biz.BizSaleRequest;
import com.company.airsales.entity.biz.BizSaleRequestItem;
import com.company.airsales.entity.md.MdCustomer;
import com.company.airsales.entity.md.MdProduct;
import com.company.airsales.entity.md.MdProject;
import com.company.airsales.entity.sys.SysUser;
import com.company.airsales.enums.ApprovalStatusEnum;
import com.company.airsales.enums.RequestStatusEnum;
import com.company.airsales.mapper.biz.BizRequestApprovalMapper;
import com.company.airsales.mapper.biz.BizSaleRequestItemMapper;
import com.company.airsales.mapper.biz.BizSaleRequestMapper;
import com.company.airsales.mapper.md.MdCustomerMapper;
import com.company.airsales.mapper.md.MdProductMapper;
import com.company.airsales.mapper.md.MdProjectMapper;
import com.company.airsales.mapper.sys.SysUserMapper;
import com.company.airsales.service.biz.SaleRequestService;
import com.company.airsales.vo.approval.ApprovalRecordVO;
import com.company.airsales.vo.request.SaleRequestDetailVO;
import com.company.airsales.vo.request.SaleRequestItemVO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SaleRequestServiceImpl implements SaleRequestService {

    private final BizSaleRequestMapper saleRequestMapper;
    private final BizSaleRequestItemMapper saleRequestItemMapper;
    private final BizRequestApprovalMapper approvalMapper;
    private final MdCustomerMapper customerMapper;
    private final MdProjectMapper projectMapper;
    private final MdProductMapper productMapper;
    private final SysUserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSaleRequest(CreateSaleRequestDTO dto, Long currentUserId) {
        SysUser user = userMapper.selectById(currentUserId);
        if (user == null) {
            throw new BizException("USER_NOT_FOUND", "当前登录用户不存在");
        }
        MdCustomer customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null) {
            throw new BizException("CUSTOMER_NOT_FOUND", "客户不存在");
        }
        MdProject project = projectMapper.selectById(dto.getProjectId());
        if (project == null) {
            throw new BizException("PROJECT_NOT_FOUND", "项目不存在");
        }
        if (!project.getCustomerId().equals(customer.getId())) {
            throw new BizException("PROJECT_CUSTOMER_MISMATCH", "项目与客户不匹配");
        }

        BizSaleRequest request = new BizSaleRequest();
        request.setRequestNo(generateBizNo("SQ"));
        request.setSalesUserId(currentUserId);
        request.setSalesUserName(user.getRealName());
        request.setCustomerId(customer.getId());
        request.setCustomerName(customer.getCustomerName());
        request.setProjectId(project.getId());
        request.setProjectName(project.getProjectName());
        request.setRequestDate(dto.getRequestDate());
        request.setRemark(dto.getRemark());
        request.setRequestStatus(RequestStatusEnum.DRAFT.getCode());
        request.setApprovalStatus(ApprovalStatusEnum.NOT_APPROVED.getCode());
        request.setFinalConfirmStatus(0);

        BigDecimal totalAmount = BigDecimal.ZERO;
        int lineNo = 1;
        saleRequestMapper.insert(request);
        for (SaleRequestItemDTO itemDTO : dto.getItems()) {
            MdProduct product = productMapper.selectById(itemDTO.getProductId());
            if (product == null) {
                throw new BizException("PRODUCT_NOT_FOUND", "产品不存在");
            }
            BizSaleRequestItem item = new BizSaleRequestItem();
            item.setRequestId(request.getId());
            item.setLineNo(lineNo++);
            item.setProductId(product.getId());
            item.setProductCode(product.getProductCode());
            item.setProductName(product.getProductName());
            item.setProductModel(product.getProductModel());
            item.setUnit(product.getUnit());
            item.setApplyQty(itemDTO.getApplyQty());
            item.setApplyPrice(itemDTO.getApplyPrice());
            item.setApplyAmount(itemDTO.getApplyQty().multiply(itemDTO.getApplyPrice()));
            item.setRemark(itemDTO.getRemark());
            saleRequestItemMapper.insert(item);
            totalAmount = totalAmount.add(item.getApplyAmount());
        }
        request.setTotalRequestAmount(totalAmount);
        saleRequestMapper.updateById(request);
        return request.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitForApproval(Long requestId, SubmitSaleRequestDTO dto, Long currentUserId) {
        BizSaleRequest request = saleRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BizException("REQUEST_NOT_FOUND", "申请单不存在");
        }
        if (!request.getSalesUserId().equals(currentUserId)) {
            throw new BizException("NO_PERMISSION", "无权提交他人申请");
        }
        if (!RequestStatusEnum.DRAFT.getCode().equals(request.getRequestStatus())
            && !RequestStatusEnum.RETURNED.getCode().equals(request.getRequestStatus())
            && !RequestStatusEnum.REJECTED.getCode().equals(request.getRequestStatus())) {
            throw new BizException("INVALID_STATUS", "当前状态不允许提交审核");
        }
        if (request.getVersion() != null && dto.getVersion() != null && !request.getVersion().equals(dto.getVersion())) {
            throw new BizException("VERSION_CONFLICT", "申请单已被修改，请刷新后重试");
        }
        List<BizSaleRequestItem> items = saleRequestItemMapper.selectList(new LambdaQueryWrapper<BizSaleRequestItem>()
            .eq(BizSaleRequestItem::getRequestId, requestId));
        if (items == null || items.isEmpty()) {
            throw new BizException("EMPTY_ITEMS", "申请明细不能为空");
        }
        BigDecimal totalAmount = items.stream()
            .map(BizSaleRequestItem::getApplyAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        request.setTotalRequestAmount(totalAmount);
        request.setRequestStatus(RequestStatusEnum.PENDING_APPROVAL.getCode());
        request.setApprovalStatus(ApprovalStatusEnum.IN_PROGRESS.getCode());
        request.setSubmitTime(LocalDateTime.now());
        saleRequestMapper.updateById(request);
    }

    @Override
    public SaleRequestDetailVO getDetail(Long requestId, Long currentUserId, boolean managerView) {
        BizSaleRequest request = saleRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BizException("REQUEST_NOT_FOUND", "申请单不存在");
        }
        if (!managerView && !request.getSalesUserId().equals(currentUserId)) {
            throw new BizException("NO_PERMISSION", "无权查看他人申请");
        }
        List<BizSaleRequestItem> items = saleRequestItemMapper.selectList(new LambdaQueryWrapper<BizSaleRequestItem>()
            .eq(BizSaleRequestItem::getRequestId, requestId)
            .orderByAsc(BizSaleRequestItem::getLineNo));
        List<BizRequestApproval> approvals = approvalMapper.selectList(new LambdaQueryWrapper<BizRequestApproval>()
            .eq(BizRequestApproval::getRequestId, requestId)
            .orderByAsc(BizRequestApproval::getApprovalRound));

        SaleRequestDetailVO vo = new SaleRequestDetailVO();
        vo.setId(request.getId());
        vo.setRequestNo(request.getRequestNo());
        vo.setSalesUserId(request.getSalesUserId());
        vo.setSalesUserName(request.getSalesUserName());
        vo.setCustomerId(request.getCustomerId());
        vo.setCustomerName(request.getCustomerName());
        vo.setProjectId(request.getProjectId());
        vo.setProjectName(request.getProjectName());
        vo.setRequestDate(request.getRequestDate());
        vo.setTotalRequestAmount(request.getTotalRequestAmount());
        vo.setRequestStatus(request.getRequestStatus());
        vo.setApprovalStatus(request.getApprovalStatus());
        vo.setFinalConfirmStatus(request.getFinalConfirmStatus());
        vo.setCurrentApproverId(request.getCurrentApproverId());
        vo.setSubmitTime(request.getSubmitTime());
        vo.setApprovedTime(request.getApprovedTime());
        vo.setRemark(request.getRemark());
        vo.setItems(items.stream().map(item -> {
            SaleRequestItemVO itemVO = new SaleRequestItemVO();
            itemVO.setId(item.getId());
            itemVO.setProductId(item.getProductId());
            itemVO.setProductCode(item.getProductCode());
            itemVO.setProductName(item.getProductName());
            itemVO.setProductModel(item.getProductModel());
            itemVO.setUnit(item.getUnit());
            itemVO.setApplyQty(item.getApplyQty());
            itemVO.setApplyPrice(item.getApplyPrice());
            itemVO.setApplyAmount(item.getApplyAmount());
            itemVO.setRemark(item.getRemark());
            return itemVO;
        }).collect(Collectors.toList()));
        vo.setApprovalRecords(approvals.stream().map(approval -> {
            ApprovalRecordVO recordVO = new ApprovalRecordVO();
            recordVO.setApprovalId(approval.getId());
            recordVO.setApprovalRound(approval.getApprovalRound());
            recordVO.setApproverId(approval.getApproverId());
            recordVO.setApproverName(approval.getApproverName());
            recordVO.setApprovalStatus(approval.getApprovalStatus());
            recordVO.setApprovalComment(approval.getApprovalComment());
            recordVO.setBeforeTotalAmount(approval.getBeforeTotalAmount());
            recordVO.setApprovedTotalAmount(approval.getApprovedTotalAmount());
            recordVO.setApprovedTime(approval.getApprovedTime());
            return recordVO;
        }).collect(Collectors.toList()));
        return vo;
    }

    private String generateBizNo(String prefix) {
        return prefix + System.currentTimeMillis();
    }
}
