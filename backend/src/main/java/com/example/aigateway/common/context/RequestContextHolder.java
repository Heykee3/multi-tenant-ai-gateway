package com.example.aigateway.common.context;

public final class RequestContextHolder {

    private static final ThreadLocal<RequestContext> HOLDER = new ThreadLocal<>();

    private RequestContextHolder() {
    }

    public static void set(RequestContext requestContext) {
        HOLDER.set(requestContext);
    }

    public static RequestContext get() {
        return HOLDER.get();
    }

    public static String getRequestId() {
        RequestContext context = HOLDER.get();
        return context == null ? null : context.getRequestId();
    }

    public static String getTraceId() {
        RequestContext context = HOLDER.get();
        return context == null ? null : context.getTraceId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
