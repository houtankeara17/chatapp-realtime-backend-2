package com.keara.chatapp_backend.api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtTokenProvider tokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            var token = header.substring(7);
            try {
                var claims = tokenProvider.parse(token);
                // you can set authentication here if desired
                request.setAttribute("userId", tokenProvider.getUserId(token));
                request.setAttribute("username", tokenProvider.getUsername(token));
            } catch (Exception e) {
                // ignore token errors - blocked by Security chain or return 401
            }
        }
        filterChain.doFilter(request, response);
    }
}
