package com.gdlr.common.web;

/**
 * 存放"本次请求的客户端 IP"的线程上下文。
 * <p>由 {@link RequestIdFilter} 在请求进入时写入、请求结束时清除；
 * service 层通过 {@link #get()} 取用，从而不必依赖 {@code HttpServletRequest}。
 * <p>只能在处理当前请求的线程里使用：{@code @Async}、线程池、定时任务、MQ 消费者
 * 中取到的都是 {@code null}（或上一次残留值），这类场景请把 IP 作为方法参数显式传入。
 */
public final class ClientIpHolder {

    /** 用 remove() 而不是 set(null) 清理，语义更明确，也不会留下空 Entry。 */
    private static final ThreadLocal<String> HOLDER = new ThreadLocal<>();

    private ClientIpHolder() {
    }

    /** 写入当前线程的客户端 IP，传 null 等价于清除。 */
    public static void set(String clientIp) {
        if (clientIp == null || clientIp.isEmpty()) {
            HOLDER.remove();
        } else {
            HOLDER.set(clientIp);
        }
    }

    /** 取当前线程的客户端 IP；不在请求线程中时返回 null。 */
    public static String get() {
        return HOLDER.get();
    }

    /** 取当前线程的客户端 IP；取不到时返回空串，便于直接落库。 */
    public static String getOrEmpty() {
        String ip = HOLDER.get();
        return ip == null ? "" : ip;
    }

    /** 是否处于一个已经解析过 IP 的请求线程中。 */
    public static boolean isPresent() {
        return HOLDER.get() != null;
    }

    /**
     * 清除当前线程的 IP。
     * <p>必须在过滤器 finally 中调用：Tomcat 复用工作线程，
     * 不清除会把上一个请求的 IP 泄漏给下一个请求。
     */
    public static void clear() {
        HOLDER.remove();
    }
}
