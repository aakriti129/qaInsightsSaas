package com.qainsight.util;

public final class Constants {

    private Constants() {}

    public static final String API_V1 = "/api/v1";
    public static final String CORRELATION_ID_HEADER = "X-Correlation-Id";
    public static final String CORRELATION_ID_MDC_KEY = "correlationId";
    public static final String TENANT_HEADER = "X-Tenant-Id";

    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    public static final double FLAKY_THRESHOLD = 0.20;
    public static final int FLAKY_LOOKBACK_RUNS = 10;
}
