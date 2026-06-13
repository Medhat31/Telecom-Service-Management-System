package com.group5.telecom.filter;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.group5.telecom.model.ApiResponse;
import com.group5.telecom.util.JsonUtil;
import com.group5.telecom.util.JwtUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebFilter("/api/*")
public class JwtAuthenticationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String path = req.getRequestURI();
        
        // Exclude authentication endpoints from token verification
        if (path.contains("/api/auth")) {
            chain.doFilter(request, response);
            return;
        }

        String authHeader = req.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            JsonUtil.toJson(res, new ApiResponse<>(false, "Missing or invalid Authorization header. Must use Bearer scheme."));
            return;
        }

        String token = authHeader.substring(7).trim();
        DecodedJWT decodedJWT = JwtUtil.verifyToken(token);
        if (decodedJWT == null) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            JsonUtil.toJson(res, new ApiResponse<>(false, "Expired or invalid authorization token."));
            return;
        }

        // Attach claims to the request attributes for downstream filters/servlets
        req.setAttribute("userId", decodedJWT.getClaim("userId").asInt());
        req.setAttribute("username", decodedJWT.getClaim("username").asString());
        req.setAttribute("role", decodedJWT.getClaim("role").asString());

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {}
}
