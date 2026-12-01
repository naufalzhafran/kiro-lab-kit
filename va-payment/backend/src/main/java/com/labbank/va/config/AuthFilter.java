package com.labbank.va.config;

import com.labbank.va.repository.CustomerRepository;
import com.labbank.va.repository.SessionRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Turns "Authorization: Bearer <token>" into the current customer. */
@Component
public class AuthFilter extends OncePerRequestFilter {

    public static final String CUSTOMER = "currentCustomer";

    private final SessionRepository sessions;
    private final CustomerRepository customers;

    public AuthFilter(SessionRepository sessions, CustomerRepository customers) {
        this.sessions = sessions;
        this.customers = customers;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return "OPTIONS".equals(request.getMethod())
                || path.equals("/api/auth/login")
                || path.startsWith("/api/callbacks/")
                || path.equals("/api/billers");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        String token = header.substring("Bearer ".length());
        var customer = sessions.findCustomerId(token).flatMap(customers::findById);
        if (customer.isEmpty()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        request.setAttribute(CUSTOMER, customer.get());
        chain.doFilter(request, response);
    }
}
