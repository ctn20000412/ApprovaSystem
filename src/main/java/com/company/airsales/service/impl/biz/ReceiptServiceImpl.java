package com.company.airsales.service.impl.biz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.airsales.common.exception.BizException;
import com.company.airsales.dto.receipt.CreateReceiptDTO;
import com.company.airsales.entity.biz.BizFinalOrder;
import com.company.airsales.entity.biz.FinReceiptRecord;
import com.company.airsales.enums.OrderStatusEnum;
import com.company.airsales.enums.ReceiptStatusEnum;
import com.company.airsales.mapper.biz.BizFinalOrderMapper;
import com.company.airsales.mapper.biz.FinReceiptRecordMapper;
import com.company.airsales.service.biz.ReceiptService;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReceiptServiceImpl implements ReceiptService {

    private final BizFinalOrderMapper finalOrderMapper;
    private final FinReceiptRecordMapper receiptRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReceipt(CreateReceiptDTO dto, Long currentUserId, String currentUserName) {
        BizFinalOrder order = finalOrderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BizException("ORDER_NOT_FOUND", "订单不存在");
        }
        if (OrderStatusEnum.CANCELED.getCode().equals(order.getOrderStatus())) {
            throw new BizException("ORDER_CANCELED", "已取消订单不可登记回款");
        }
        if (dto.getReceiptAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("INVALID_RECEIPT_AMOUNT", "回款金额必须大于0");
        }
        BigDecimal newReceivedAmount = order.getTotalReceivedAmount().add(dto.getReceiptAmount());
        if (newReceivedAmount.compareTo(order.getTotalOrderAmount()) > 0) {
            throw new BizException("RECEIPT_OVER_LIMIT", "累计回款金额不能超过订单总金额");
        }

        FinReceiptRecord record = new FinReceiptRecord();
        record.setReceiptNo("SK" + System.currentTimeMillis());
        record.setOrderId(order.getId());
        record.setOrderNo(order.getOrderNo());
        record.setSalesUserId(order.getSalesUserId());
        record.setSalesUserName(order.getSalesUserName());
        record.setCustomerId(order.getCustomerId());
        record.setCustomerName(order.getCustomerName());
        record.setProjectId(order.getProjectId());
        record.setProjectName(order.getProjectName());
        record.setReceiptDate(dto.getReceiptDate());
        record.setReceiptAmount(dto.getReceiptAmount());
        record.setReceiptMethod(dto.getReceiptMethod());
        record.setRemark(dto.getRemark());
        receiptRecordMapper.insert(record);

        order.setTotalReceivedAmount(newReceivedAmount);
        order.setUnpaidAmount(order.getTotalOrderAmount().subtract(newReceivedAmount));
        if (order.getUnpaidAmount().compareTo(BigDecimal.ZERO) == 0) {
            order.setReceiptStatus(ReceiptStatusEnum.RECEIVED.getCode());
            order.setOrderStatus(OrderStatusEnum.COMPLETED.getCode());
            record.setReceiptStatus(ReceiptStatusEnum.RECEIVED.getCode());
        } else {
            order.setReceiptStatus(ReceiptStatusEnum.PARTIAL_RECEIVED.getCode());
            record.setReceiptStatus(ReceiptStatusEnum.PARTIAL_RECEIVED.getCode());
        }
        finalOrderMapper.updateById(order);
        receiptRecordMapper.updateById(record);
        return record.getId();
    }
}
