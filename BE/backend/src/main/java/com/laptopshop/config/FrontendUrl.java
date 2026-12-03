package com.laptopshop.config;

/** Ghép link trỏ về frontend từ giá trị app.frontend.url. */
public final class FrontendUrl {

    private FrontendUrl() {
    }

    /**
     * @param configured một origin, hoặc danh sách ngăn cách bằng dấu phẩy (dùng chung với CORS); lấy origin đầu tiên
     * @param path đường dẫn bắt đầu bằng "/"
     */
    public static String link(String configured, String path) {
        String origin = configured.split(",")[0].trim();
        while (origin.endsWith("/")) {
            origin = origin.substring(0, origin.length() - 1);
        }
        return origin + path;
    }
}
