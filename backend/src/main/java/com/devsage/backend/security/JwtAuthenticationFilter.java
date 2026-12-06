
package com.devsage.backend.security;

import com.devsage.backend.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        if (authorizationHeader == null) {
            log.info("JWT filter: no Authorization header for {}",
                    request.getRequestURI());
        } else if (!authorizationHeader.startsWith("Bearer ")) {
            log.warn("JWT filter: Authorization header is not Bearer");
        } else {
            String token = authorizationHeader.substring(7);

            try {
                UUID userId = jwtService.extractUserId(token);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userId,
                                null,
                                List.of()
                        );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                log.info("JWT filter: authentication successful for user {}",
                        userId);

            } catch (Exception exception) {
                SecurityContextHolder.clearContext();

                log.warn("JWT filter: token validation failed: {}",
                        exception.toString());
            }
        }

        filterChain.doFilter(request, response);
    }
}
