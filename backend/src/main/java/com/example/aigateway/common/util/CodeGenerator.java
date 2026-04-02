package com.example.aigateway.common.util;

import cn.hutool.core.util.IdUtil;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class CodeGenerator {

    private static final DateTimeFormatter BILL_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private CodeGenerator() {
    }

    public static String generateAppCode() {
        return "app-" + IdUtil.fastSimpleUUID().substring(0, 12);
    }

    public static String generateRequestId() {
        return LocalDateTime.now(DateTimeUtils.ZONE_ID).format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + "-"
                + IdUtil.fastSimpleUUID().substring(0, 8);
    }

    public static String generateBillNo(String prefix) {
        return prefix + LocalDateTime.now(DateTimeUtils.ZONE_ID).format(BILL_FORMATTER);
    }

    public static String generateSecret() {
        return "sk_" + IdUtil.fastSimpleUUID() + IdUtil.fastSimpleUUID().substring(0, 8);
    }

    public static String generateObjectKey(String filename) {
        return IdUtil.fastSimpleUUID() + "-" + filename;
    }
}
