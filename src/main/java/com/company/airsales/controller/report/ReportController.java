package com.company.airsales.controller.report;

import com.company.airsales.common.model.ApiResponse;
import com.company.airsales.common.model.PageResult;
import com.company.airsales.dto.report.ReportQueryDTO;
import com.company.airsales.service.biz.ReportService;
import com.company.airsales.vo.report.DimensionStatVO;
import com.company.airsales.vo.report.MonthlySalesReportVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/monthly-sales")
    public ApiResponse<MonthlySalesReportVO> monthlySales(ReportQueryDTO query,
                                                          @RequestHeader("X-User-Id") Long currentUserId,
                                                          @RequestHeader(value = "X-Manager-View", defaultValue = "false") boolean managerView) {
        return ApiResponse.success(reportService.getMonthlySalesReport(query, currentUserId, managerView));
    }

    @GetMapping("/sales-person")
    public ApiResponse<PageResult<DimensionStatVO>> salesPerson(ReportQueryDTO query,
                                                                @RequestHeader("X-User-Id") Long currentUserId,
                                                                @RequestHeader(value = "X-Manager-View", defaultValue = "false") boolean managerView) {
        return ApiResponse.success(reportService.getSalesPersonStats(query, currentUserId, managerView));
    }

    @GetMapping("/customers")
    public ApiResponse<PageResult<DimensionStatVO>> customers(ReportQueryDTO query,
                                                              @RequestHeader("X-User-Id") Long currentUserId,
                                                              @RequestHeader(value = "X-Manager-View", defaultValue = "false") boolean managerView) {
        return ApiResponse.success(reportService.getCustomerStats(query, currentUserId, managerView));
    }

    @GetMapping("/projects")
    public ApiResponse<PageResult<DimensionStatVO>> projects(ReportQueryDTO query,
                                                             @RequestHeader("X-User-Id") Long currentUserId,
                                                             @RequestHeader(value = "X-Manager-View", defaultValue = "false") boolean managerView) {
        return ApiResponse.success(reportService.getProjectStats(query, currentUserId, managerView));
    }

    @GetMapping("/products")
    public ApiResponse<PageResult<DimensionStatVO>> products(ReportQueryDTO query,
                                                             @RequestHeader("X-User-Id") Long currentUserId,
                                                             @RequestHeader(value = "X-Manager-View", defaultValue = "false") boolean managerView) {
        return ApiResponse.success(reportService.getProductStats(query, currentUserId, managerView));
    }
}
