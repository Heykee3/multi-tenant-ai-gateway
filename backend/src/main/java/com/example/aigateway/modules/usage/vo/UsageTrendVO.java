package com.example.aigateway.modules.usage.vo;

import java.math.BigDecimal;
import java.util.List;
import lombok.Data;

@Data
public class UsageTrendVO {

    private List<String> xAxis;
    private List<Long> requestCountSeries;
    private List<Long> tokenSeries;
    private List<BigDecimal> amountSeries;
    private List<BigDecimal> successRateSeries;
}
