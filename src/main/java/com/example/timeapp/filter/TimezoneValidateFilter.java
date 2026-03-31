package com.example.timeapp.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.ZoneOffset;

@WebFilter("/time")
public class TimezoneValidateFilter implements Filter {

    @Override
    public void doFilter(jakarta.servlet.ServletRequest request,
                         jakarta.servlet.ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String timezone = req.getParameter("timezone");

        if (timezone != null && !timezone.isBlank() && !isValidTimezone(timezone)) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.setContentType("text/html; charset=UTF-8");
            resp.getWriter().write("Invalid timezone");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isValidTimezone(String timezone) {
        if ("UTC".equalsIgnoreCase(timezone)) {
            return true;
        }

        String normalized = timezone.toUpperCase().replace("UTC", "");

        if (!normalized.matches("[+-]\\d{1,2}")) {
            return false;
        }

        try {
            int hours = Integer.parseInt(normalized);
            ZoneOffset.ofHours(hours);
            return hours >= -18 && hours <= 18;
        } catch (Exception e) {
            return false;
        }
    }
}
