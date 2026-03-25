package com.company.airsales.mapper.biz;

import com.company.airsales.dto.report.ReportQueryDTO;
import com.company.airsales.vo.report.DimensionStatVO;
import com.company.airsales.vo.report.MonthlySalesReportVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ReportStatisticsMapper {

    MonthlySalesReportVO selectMonthlySalesSummary(@Param("query") ReportQueryDTO query);

    List<DimensionStatVO> selectSalesPersonStats(@Param("query") ReportQueryDTO query);

    List<DimensionStatVO> selectCustomerStats(@Param("query") ReportQueryDTO query);

    List<DimensionStatVO> selectProjectStats(@Param("query") ReportQueryDTO query);

    List<DimensionStatVO> selectProductStats(@Param("query") ReportQueryDTO query);
}
