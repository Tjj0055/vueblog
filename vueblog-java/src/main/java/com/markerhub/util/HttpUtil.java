package com.markerhub.util;

import cn.hutool.json.JSONUtil;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class HttpUtil {

    public static final String AUTHORIZATION_HEADER = "Authorization";

    private static final String ALLOWED_METHODS = "GET,POST,OPTIONS,PUT,DELETE";

    public static String getJwt(ServletRequest request) {
        return ((HttpServletRequest) request).getHeader(AUTHORIZATION_HEADER);
    }

    public static void writeJson(ServletResponse response, Object body) {
        try {
            ((HttpServletResponse) response).getWriter().print(JSONUtil.toJsonStr(body));
        } catch (IOException ioException) {

        }
    }

    /**
     * 跨域时会首先发送一个OPTIONS请求，返回true表示该请求已经处理完毕
     */
    public static boolean setCorsHeaders(HttpServletRequest request, HttpServletResponse response) {
        response.setHeader("Access-control-Allow-Origin", request.getHeader("Origin"));
        response.setHeader("Access-Control-Allow-Methods", ALLOWED_METHODS);
        response.setHeader("Access-Control-Allow-Headers", request.getHeader("Access-Control-Request-Headers"));

        if (request.getMethod().equals(RequestMethod.OPTIONS.name())) {
            response.setStatus(org.springframework.http.HttpStatus.OK.value());
            return true;
        }
        return false;
    }

}
