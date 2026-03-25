package com.company.airsales.service.impl.biz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.airsales.common.exception.BizException;
import com.company.airsales.common.model.PageResult;
import com.company.airsales.dto.order.ConfirmFinalOrderDTO;
import com.company.airsales.dto.order.ConfirmOrderItemDTO;
import com.company.airsales.dto.order.OrderQueryDTO;
import com.company.airsales.entity.biz.BizFinalOrder;
import com.company.airsales.entity.biz.BizFinalOrderItem;
import com.company.airsales.entity.biz.BizSaleRequest;
import com.company.airsales.entity.biz.BizSaleRequestItem;
import com.company.airsales.enums.ApprovalStatusEnum;
import com.company.airsales.enums.OrderStatusEnum;
import com.company.airsales.enums.OutboundStatusEnum;
import com.company.airsales.enums.ReceiptStatusEnum;
import com.company.airsales.enums.RequestStatusEnum;
import com.company.airsales.mapper.biz.BizFinalOrderItemMapper;
import com.company.airsales.mapper.biz.BizFinalOrderMapper;
import com.company.airsales.mapper.biz.BizSaleRequestItemMapper;
import com.company.airsales.mapper.biz.BizSaleRequestMapper;
import com.company.airsales.service.biz.OrderService;
import com.company.airsales.service.biz.StockService;
import com.company.airsales.vo.order.OrderDetailVO;
import com.company.airsales.vo.order.OrderItemVO;
import com.company.airsales.vo.order.OrderListVO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final long DEFAULT_WAREHOUSE_ID = 1L;

    private final BizSaleRequestMapper saleRequestMapper;
    private final BizSaleRequestItemMapper requestItemMapper;
    private final BizFinalOrderMapper finalOrderMapper;
    private final BizFinalOrderItemMapper finalOrderItemMapper;
    private final StockService stockService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long confirmFinalOrder(ConfirmFinalOrderDTO dto, Long currentUserId, String currentUserName) {
        BizSaleRequest request = saleRequestMapper.selectById(dto.getRequestId());
        if (request == null) {
            throw new BizException("REQUEST_NOT_FOUND", "申请单不存在");
        }
        if (!request.getSalesUserId().equals(currentUserId)) {
            throw new BizException("NO_PERMISSION", "无权确认他人订单");
        }
        if (!RequestStatusEnum.PENDING_ORDER_CONFIRM.getCode().equals(request.getRequestStatus())) {
            throw new BizException("INVALID_STATUS", "当前申请状态不允许确认最终订单");
        }
        if (!ApprovalStatusEnum.APPROVED.getCode().equals(request.getApprovalStatus())
            && !ApprovalStatusEnum.APPROVED_WITH_ADJUSTMENT.getCode().equals(request.getApprovalStatus())) {
            throw new BizException("APPROVAL_NOT_PASS", "申请尚未审核通过");
        }
        boolean exists = finalOrderMapper.selectCount(new LambdaQueryWrapper<BizFinalOrder>()
            .eq(BizFinalOrder::getSourceRequestId, request.getId())) > 0;
        if (exists) {
            throw new BizException("ORDER_EXISTS", "该申请已生成最终订单");
        }

        List<BizSaleRequestItem> requestItems = requestItemMapper.selectList(new LambdaQueryWrapper<BizSaleRequestItem>()
            .eq(BizSaleRequestItem::getRequestId, request.getId()));
        if (requestItems.isEmpty()) {
            throw new BizException("EMPTY_ITEMS", "申请明细不能为空");
        }

        BizFinalOrder order = new BizFinalOrder();
        order.setOrderNo(generateBizNo("SO"));
        order.setSourceRequestId(request.getId());
        order.setSourceRequestNo(request.getRequestNo());
        order.setSalesUserId(request.getSalesUserId());
        order.setSalesUserName(request.getSalesUserName());
        order.setCustomerId(request.getCustomerId());
        order.setCustomerName(request.getCustomerName());
        order.setProjectId(request.getProjectId());
        order.setProjectName(request.getProjectName());
        order.setOrderDate(dto.getOrderDate());
        order.setOrderStatus(OrderStatusEnum.EXECUTING.getCode());
        order.setOutboundStatus(OutboundStatusEnum.ALL_OUTBOUND.getCode());
        order.setReceiptStatus(ReceiptStatusEnum.NOT_RECEIVED.getCode());
        order.setConfirmUserId(currentUserId);
        order.setConfirmTime(LocalDateTime.now());
        order.setRemark(dto.getRemark());
        order.setTotalOrderAmount(calculateOrderTotal(dto));
        order.setTotalOutboundAmount(order.getTotalOrderAmount());
        order.setTotalReceivedAmount(BigDecimal.ZERO);
        order.setUnpaidAmount(order.getTotalOrderAmount());
        finalOrderMapper.insert(order);

        int lineNo = 1;
        for (ConfirmOrderItemDTO itemDTO : dto.getItems()) {
            BizFinalOrderItem item = new BizFinalOrderItem();
            item.setOrderId(order.getId());
            item.setLineNo(lineNo++);
            item.setSourceRequestItemId(itemDTO.getSourceRequestItemId());
            item.setProductId(itemDTO.getProductId());
            item.setDealQty(itemDTO.getDealQty());
            item.setDealPrice(itemDTO.getDealPrice());
            item.setDealAmount(itemDTO.getDealQty().multiply(itemDTO.getDealPrice()));
            item.setOutboundQty(itemDTO.getDealQty());
            item.setPendingOutboundQty(BigDecimal.ZERO);
            finalOrderItemMapper.insert(item);

            // 系统假设，待确认：当前默认从主仓库扣减库存。
            stockService.deductStock(itemDTO.getProductId(), DEFAULT_WAREHOUSE_ID, itemDTO.getDealQty(), currentUserId);
        }

        request.setRequestStatus(RequestStatusEnum.COMPLETED.getCode());
        request.setFinalConfirmStatus(1);
        saleRequestMapper.updateById(request);
        return order.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deductStockByOrder(Long orderId, Long operatorId) {
        BizFinalOrder order = finalOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("ORDER_NOT_FOUND", "订单不存在");
        }
        List<BizFinalOrderItem> items = finalOrderItemMapper.selectList(new LambdaQueryWrapper<BizFinalOrderItem>()
            .eq(BizFinalOrderItem::getOrderId, orderId));
        for (BizFinalOrderItem item : items) {
            if (item.getPendingOutboundQty() != null && item.getPendingOutboundQty().compareTo(BigDecimal.ZERO) > 0) {
                stockService.deductStock(item.getProductId(), DEFAULT_WAREHOUSE_ID, item.getPendingOutboundQty(), operatorId);
                item.setOutboundQty(item.getOutboundQty().add(item.getPendingOutboundQty()));
                item.setPendingOutboundQty(BigDecimal.ZERO);
                finalOrderItemMapper.updateById(item);
            }
        }
        order.setOutboundStatus(OutboundStatusEnum.ALL_OUTBOUND.getCode());
        finalOrderMapper.updateById(order);
    }

    @Override
    public PageResult<OrderListVO> pageQuery(OrderQueryDTO query, Long currentUserId, boolean managerView) {
        LambdaQueryWrapper<BizFinalOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(query.getOrderNo() != null && !query.getOrderNo().isBlank(), BizFinalOrder::getOrderNo, query.getOrderNo())
            .like(query.getSourceRequestNo() != null && !query.getSourceRequestNo().isBlank(), BizFinalOrder::getSourceRequestNo, query.getSourceRequestNo())
            .eq(query.getCustomerId() != null, BizFinalOrder::getCustomerId, query.getCustomerId())
            .eq(query.getProjectId() != null, BizFinalOrder::getProjectId, query.getProjectId())
            .eq(query.getOrderStatus() != null, BizFinalOrder::getOrderStatus, query.getOrderStatus())
            .eq(query.getOutboundStatus() != null, BizFinalOrder::getOutboundStatus, query.getOutboundStatus())
            .eq(query.getReceiptStatus() != null, BizFinalOrder::getReceiptStatus, query.getReceiptStatus())
            .ge(query.getDateStart() != null, BizFinalOrder::getOrderDate, query.getDateStart())
            .le(query.getDateEnd() != null, BizFinalOrder::getOrderDate, query.getDateEnd())
            .eq(!managerView, BizFinalOrder::getSalesUserId, currentUserId)
            .eq(managerView && query.getSalesUserId() != null, BizFinalOrder::getSalesUserId, query.getSalesUserId())
            .orderByDesc(BizFinalOrder::getOrderDate);
        List<OrderListVO> list = finalOrderMapper.selectList(wrapper).stream().map(order -> {
            OrderListVO vo = new OrderListVO();
            vo.setId(order.getId());
            vo.setOrderNo(order.getOrderNo());
            vo.setSourceRequestId(order.getSourceRequestId());
            vo.setSourceRequestNo(order.getSourceRequestNo());
            vo.setSalesUserId(order.getSalesUserId());
            vo.setSalesUserName(order.getSalesUserName());
            vo.setCustomerId(order.getCustomerId());
            vo.setCustomerName(order.getCustomerName());
            vo.setProjectId(order.getProjectId());
            vo.setProjectName(order.getProjectName());
            vo.setOrderDate(order.getOrderDate());
            vo.setTotalOrderAmount(order.getTotalOrderAmount());
            vo.setOrderStatus(order.getOrderStatus());
            vo.setOutboundStatus(order.getOutboundStatus());
            vo.setReceiptStatus(order.getReceiptStatus());
            return vo;
        }).collect(Collectors.toList());
        return PageResult.<OrderListVO>builder()
            .pageNum(query.getPageNum())
            .pageSize(query.getPageSize())
            .pages(1)
            .total(list.size())
            .list(list)
            .build();
    }

    @Override
    public OrderDetailVO getDetail(Long orderId, Long currentUserId, boolean managerView) {
        BizFinalOrder order = finalOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("ORDER_NOT_FOUND", "订单不存在");
        }
        if (!managerView && !order.getSalesUserId().equals(currentUserId)) {
            throw new BizException("NO_PERMISSION", "无权查看他人订单");
        }
        List<OrderItemVO> items = finalOrderItemMapper.selectList(new LambdaQueryWrapper<BizFinalOrderItem>()
                .eq(BizFinalOrderItem::getOrderId, orderId)
                .orderByAsc(BizFinalOrderItem::getLineNo))
            .stream()
            .map(item -> {
                OrderItemVO vo = new OrderItemVO();
                vo.setId(item.getId());
                vo.setProductId(item.getProductId());
                vo.setProductCode(item.getProductCode());
                vo.setProductName(item.getProductName());
                vo.setProductModel(item.getProductModel());
                vo.setUnit(item.getUnit());
                vo.setDealQty(item.getDealQty());
                vo.setDealPrice(item.getDealPrice());
                vo.setDealAmount(item.getDealAmount());
                vo.setOutboundQty(item.getOutboundQty());
                vo.setPendingOutboundQty(item.getPendingOutboundQty());
                return vo;
            }).collect(Collectors.toList());
        OrderDetailVO vo = new OrderDetailVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setSourceRequestId(order.getSourceRequestId());
        vo.setSourceRequestNo(order.getSourceRequestNo());
        vo.setSalesUserId(order.getSalesUserId());
        vo.setSalesUserName(order.getSalesUserName());
        vo.setCustomerId(order.getCustomerId());
        vo.setCustomerName(order.getCustomerName());
        vo.setProjectId(order.getProjectId());
        vo.setProjectName(order.getProjectName());
        vo.setOrderDate(order.getOrderDate());
        vo.setTotalOrderAmount(order.getTotalOrderAmount());
        vo.setOrderStatus(order.getOrderStatus());
        vo.setOutboundStatus(order.getOutboundStatus());
        vo.setReceiptStatus(order.getReceiptStatus());
        vo.setTotalOutboundAmount(order.getTotalOutboundAmount());
        vo.setTotalReceivedAmount(order.getTotalReceivedAmount());
        vo.setUnpaidAmount(order.getUnpaidAmount());
        vo.setConfirmUserId(order.getConfirmUserId());
        vo.setConfirmTime(order.getConfirmTime());
        vo.setRemark(order.getRemark());
        vo.setItems(items);
        return vo;
    }

    private BigDecimal calculateOrderTotal(ConfirmFinalOrderDTO dto) {
        return dto.getItems().stream()
            .map(item -> item.getDealQty().multiply(item.getDealPrice()))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String generateBizNo(String prefix) {
        return prefix + System.currentTimeMillis();
    }
}
