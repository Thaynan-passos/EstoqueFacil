package com.EstoqueFacil.EstoqueFacil.utils;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Propaga automaticamente o identificador da aba ({@code ?tab=...}) em links {@code th:href},
 * formulários {@code th:action} e redirecionamentos {@code redirect:/...}.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class TabSessionFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        HttpServletResponse wrapped = new HttpServletResponseWrapper(response) {
            @Override
            public String encodeURL(String url) {
                String encoded = super.encodeURL(url);
                String tabId = TabSessionSupport.resolveTabId(request);
                return TabSessionSupport.appendTabParam(encoded, tabId, request.getServerName());
            }

            @Override
            public String encodeRedirectURL(String url) {
                String encoded = super.encodeRedirectURL(url);
                String tabId = TabSessionSupport.resolveTabId(request);
                return TabSessionSupport.appendTabParam(encoded, tabId, request.getServerName());
            }
        };

        filterChain.doFilter(request, wrapped);
    }
}
