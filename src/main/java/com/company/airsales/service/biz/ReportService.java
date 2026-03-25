package com.company.airsales.service.biz;

import com.company.airsales.common.model.PageResult;
import com.company.airsales.dto.report.ReportQueryDTO;
import com.company.airsales.vo.report.DimensionStatVO;
import com.company.airsales.vo.report.MonthlySalesReportVO;

public interface ReportService {

    MonthlySalesReportVO getMonthlySalesReport(ReportQueryDTO query, Long currentUserId, boolean managerView);

    PageResult<DimensionStatVO> getSalesPersonStats(ReportQueryDTO query, Long currentUserId, boolean managerView);

    PageResult<DimensionStatVO> getCustomerStats(ReportQueryDTO query, Long currentUserId, boolean managerView);

    PageResult<DimensionStatVO> getProjectStats(ReportQueryDTO query, Long currentUserId, boolean managerView);

    PageResult<DimensionStatVO> getProductStats(ReportQueryDTO query, Long currentUserId, boolean managerView);
}
