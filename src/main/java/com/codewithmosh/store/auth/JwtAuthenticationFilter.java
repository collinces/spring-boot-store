package com.codewithmosh.store.filters;

import com.codewithmosh.store.services.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@AllArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        var authHeader = request.getHeader("Authorization"); // obtain Authorization value from request
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response); // pass request to next filter in chain
            return;
        }

        // extract token from header and validate
        var token = authHeader.replace("Bearer ", "");
        var jwt = jwtService.parseToken(token);

        /* if token not valid we pass request to next filter in chain */
        if (jwt == null || jwt.isExpired()) {
            filterChain.doFilter(request, response);
            return;
        }

        // At this point user is authenticated and can have access to resources
        // store userId as principal in authentication token

        var authentication = new UsernamePasswordAuthenticationToken(jwt.getUserId(), null, List.of(new SimpleGrantedAuthority("ROLE_" + jwt.getRole())));
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request)); // extra meta data

        SecurityContextHolder.getContext().setAuthentication(authentication); // store information about currently authenticated user
        filterChain.doFilter(request, response); // pass control to next filter chain

    }
}
