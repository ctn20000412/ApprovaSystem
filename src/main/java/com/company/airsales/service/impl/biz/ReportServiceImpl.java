package com.company.airsales.service.impl.biz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.airsales.common.model.PageResult;
import com.company.airsales.dto.report.ReportQueryDTO;
import com.company.airsales.entity.biz.BizFinalOrder;
import com.company.airsales.entity.biz.BizFinalOrderItem;
import com.company.airsales.entity.biz.FinReceiptRecord;
import com.company.airsales.mapper.biz.BizFinalOrderItemMapper;
import com.company.airsales.mapper.biz.BizFinalOrderMapper;
import com.company.airsales.mapper.biz.FinReceiptRecordMapper;
import com.company.airsales.service.biz.ReportService;
import com.company.airsales.vo.report.DimensionStatVO;
import com.company.airsales.vo.report.MonthlySalesReportVO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final BizFinalOrderMapper finalOrderMapper;
    private final BizFinalOrderItemMapper finalOrderItemMapper;
    private final FinReceiptRecordMapper receiptRecordMapper;

    @Override
    public MonthlySalesReportVO getMonthlySalesReport(ReportQueryDTO query, Long currentUserId, boolean managerView) {
        LocalDate monthStart = getMonthStart(query.getStatMonth());
        LocalDate monthEnd = YearMonth.from(monthStart).atEndOfMonth();

        List<BizFinalOrder> orders = finalOrderMapper.selectList(new LambdaQueryWrapper<BizFinalOrder>()
            .ge(BizFinalOrder::getOrderDate, monthStart)
            .le(BizFinalOrder::getOrderDate, monthEnd)
            .eq(!managerView, BizFinalOrder::getSalesUserId, currentUserId)
            .eq(managerView && query.getSalesUserId() != null, BizFinalOrder::getSalesUserId, query.getSalesUserId()));

        List<FinReceiptRecord> receipts = receiptRecordMapper.selectList(new LambdaQueryWrapper<FinReceiptRecord>()
            .ge(FinReceiptRecord::getReceiptDate, monthStart)
            .le(FinReceiptRecord::getReceiptDate, monthEnd)
            .eq(!managerView, FinReceiptRecord::getSalesUserId, currentUserId)
            .eq(managerView && query.getSalesUserId() != null, FinReceiptRecord::getSalesUserId, query.getSalesUserId()));

        MonthlySalesReportVO vo = new MonthlySalesReportVO();
        vo.setStatMonth(query.getStatMonth());
        vo.setCompanySalesAmount(sumOrderAmount(orders));
        vo.setCompanyReceiptAmount(sumReceiptAmount(receipts));
        vo.setUnpaidAmount(sumUnpaidAmount(orders));
        vo.setOrderCount(orders.size());
        if (vo.getCompanySalesAmount().compareTo(BigDecimal.ZERO) == 0) {
            vo.setReceiptRate(BigDecimal.ZERO);
        } else {
            vo.setReceiptRate(vo.getCompanyReceiptAmount().divide(vo.getCompanySalesAmount(), 4, java.math.RoundingMode.HALF_UP));
        }
        return vo;
    }

    @Override
    public PageResult<DimensionStatVO> getSalesPersonStats(ReportQueryDTO query, Long currentUserId, boolean managerView) {
        List<DimensionStatVO> list = buildOrderDimensionStats(query, currentUserId, managerView,
            BizFinalOrder::getSalesUserId, BizFinalOrder::getSalesUserName);
        return buildPageResult(query, list);
    }

    @Override
    public PageResult<DimensionStatVO> getCustomerStats(ReportQueryDTO query, Long currentUserId, boolean managerView) {
        List<DimensionStatVO> list = buildOrderDimensionStats(query, currentUserId, managerView,
            BizFinalOrder::getCustomerId, BizFinalOrder::getCustomerName);
        return buildPageResult(query, list);
    }

    @Override
    public PageResult<DimensionStatVO> getProjectStats(ReportQueryDTO query, Long currentUserId, boolean managerView) {
        List<DimensionStatVO> list = buildOrderDimensionStats(query, currentUserId, managerView,
            BizFinalOrder::getProjectId, BizFinalOrder::getProjectName);
        return buildPageResult(query, list);
    }

    @Override
    public PageResult<DimensionStatVO> getProductStats(ReportQueryDTO query, Long currentUserId, boolean managerView) {
        LocalDate monthStart = getMonthStart(query.getStatMonth());
        LocalDate monthEnd = YearMonth.from(monthStart).atEndOfMonth();
        List<BizFinalOrder> orders = finalOrderMapper.selectList(new LambdaQueryWrapper<BizFinalOrder>()
            .ge(BizFinalOrder::getOrderDate, monthStart)
            .le(BizFinalOrder::getOrderDate, monthEnd)
            .eq(!managerView, BizFinalOrder::getSalesUserId, currentUserId)
            .eq(managerView && query.getSalesUserId() != null, BizFinalOrder::getSalesUserId, query.getSalesUserId()));
        if (orders.isEmpty()) {
            return buildPageResult(query, new ArrayList<>());
        }
        List<Long> orderIds = orders.stream().map(BizFinalOrder::getId).toList();
        Map<Long, BizFinalOrder> orderMap = orders.stream().collect(Collectors.toMap(BizFinalOrder::getId, o -> o));
        List<BizFinalOrderItem> items = finalOrderItemMapper.selectList(new LambdaQueryWrapper<BizFinalOrderItem>()
            .in(BizFinalOrderItem::getOrderId, orderIds)
            .eq(query.getProductId() != null, BizFinalOrderItem::getProductId, query.getProductId()));

        Map<Long, DimensionStatVO> result = new LinkedHashMap<>();
        for (BizFinalOrderItem item : items) {
            DimensionStatVO vo = result.computeIfAbsent(item.getProductId(), key -> {
                DimensionStatVO stat = new DimensionStatVO();
                stat.setDimensionId(item.getProductId());
                stat.setDimensionName(item.getProductName());
                stat.setSalesAmount(BigDecimal.ZERO);
                stat.setReceiptAmount(BigDecimal.ZERO);
                stat.setUnpaidAmount(BigDecimal.ZERO);
                stat.setProductQty(BigDecimal.ZERO);
                stat.setOrderCount(0);
                return stat;
            });
            BizFinalOrder order = orderMap.get(item.getOrderId());
            vo.setSalesAmount(vo.getSalesAmount().add(item.getDealAmount()));
            vo.setProductQty(vo.getProductQty().add(item.getDealQty()));
            vo.setOrderCount(vo.getOrderCount() + 1);
            if (order != null) {
                vo.setUnpaidAmount(vo.getUnpaidAmount().add(order.getUnpaidAmount()));
            }
        }
        return buildPageResult(query, new ArrayList<>(result.values()));
    }

    private <K> List<DimensionStatVO> buildOrderDimensionStats(ReportQueryDTO query,
                                                               Long currentUserId,
                                                               boolean managerView,
                                                               java.util.function.Function<BizFinalOrder, Long> idGetter,
                                                               java.util.function.Function<BizFinalOrder, String> nameGetter) {
        LocalDate monthStart = getMonthStart(query.getStatMonth());
        LocalDate monthEnd = YearMonth.from(monthStart).atEndOfMonth();
        List<BizFinalOrder> orders = finalOrderMapper.selectList(new LambdaQueryWrapper<BizFinalOrder>()
            .ge(BizFinalOrder::getOrderDate, monthStart)
            .le(BizFinalOrder::getOrderDate, monthEnd)
            .eq(!managerView, BizFinalOrder::getSalesUserId, currentUserId)
            .eq(managerView && query.getSalesUserId() != null, BizFinalOrder::getSalesUserId, query.getSalesUserId())
            .eq(query.getCustomerId() != null, BizFinalOrder::getCustomerId, query.getCustomerId())
            .eq(query.getProjectId() != null, BizFinalOrder::getProjectId, query.getProjectId()));

        Map<Long, DimensionStatVO> result = new LinkedHashMap<>();
        for (BizFinalOrder order : orders) {
            Long id = idGetter.apply(order);
            DimensionStatVO vo = result.computeIfAbsent(id, key -> {
                DimensionStatVO stat = new DimensionStatVO();
                stat.setDimensionId(id);
                stat.setDimensionName(nameGetter.apply(order));
                stat.setSalesAmount(BigDecimal.ZERO);
                stat.setReceiptAmount(BigDecimal.ZERO);
                stat.setUnpaidAmount(BigDecimal.ZERO);
                stat.setProductQty(BigDecimal.ZERO);
                stat.setOrderCount(0);
                return stat;
            });
            vo.setSalesAmount(vo.getSalesAmount().add(order.getTotalOrderAmount()));
            vo.setUnpaidAmount(vo.getUnpaidAmount().add(order.getUnpaidAmount()));
            vo.setReceiptAmount(vo.getReceiptAmount().add(order.getTotalReceivedAmount()));
            vo.setOrderCount(vo.getOrderCount() + 1);
        }
        return result.values().stream()
            .sorted(Comparator.comparing(DimensionStatVO::getSalesAmount).reversed())
            .collect(Collectors.toList());
    }

    private PageResult<DimensionStatVO> buildPageResult(ReportQueryDTO query, List<DimensionStatVO> list) {
        return PageResult.<DimensionStatVO>builder()
            .pageNum(query.getPageNum())
            .pageSize(query.getPageSize())
            .total(list.size())
            .pages(1)
            .list(list)
            .build();
    }

    private LocalDate getMonthStart(String statMonth) {
        YearMonth ym = (statMonth == null || statMonth.isBlank()) ? YearMonth.now() : YearMonth.parse(statMonth);
        return ym.atDay(1);
    }

    private BigDecimal sumOrderAmount(List<BizFinalOrder> orders) {
        return orders.stream().map(BizFinalOrder::getTotalOrderAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumReceiptAmount(List<FinReceiptRecord> receipts) {
        return receipts.stream().map(FinReceiptRecord::getReceiptAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumUnpaidAmount(List<BizFinalOrder> orders) {
        return orders.stream().map(BizFinalOrder::getUnpaidAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
