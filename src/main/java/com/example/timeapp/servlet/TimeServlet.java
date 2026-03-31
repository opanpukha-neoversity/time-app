package com.example.timeapp.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import java.util.Locale;
import org.thymeleaf.templateresolver.FileTemplateResolver;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@WebServlet("/time")
public class TimeServlet extends HttpServlet {

    private TemplateEngine templateEngine;
    private static final String DEFAULT_TIMEZONE = "UTC";
    private static final String COOKIE_NAME = "lastTimezone";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void init() throws ServletException {
        FileTemplateResolver templateResolver = new FileTemplateResolver();
        String templatesPath = getServletContext().getRealPath("/WEB-INF/templates/");

        templateResolver.setPrefix(templatesPath + "/");
        templateResolver.setSuffix(".html");
        templateResolver.setCharacterEncoding("UTF-8");
        templateResolver.setTemplateMode("HTML");
        templateResolver.setCacheable(false);

        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(templateResolver);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String timezone = req.getParameter("timezone");

        if (timezone == null || timezone.isBlank()) {
            timezone = getTimezoneFromCookie(req);
        }

        if (timezone == null || timezone.isBlank()) {
            timezone = DEFAULT_TIMEZONE;
        }

        ZoneOffset zoneOffset = parseZoneOffset(timezone);
        LocalDateTime now = LocalDateTime.now(zoneOffset);
        String formattedTime = now.format(FORMATTER);

        if (req.getParameter("timezone") != null && !req.getParameter("timezone").isBlank()) {
            Cookie cookie = new Cookie(COOKIE_NAME, timezone);
            cookie.setMaxAge(60 * 60 * 24 * 30);
            cookie.setPath("/");
            resp.addCookie(cookie);
        }

        resp.setContentType("text/html; charset=UTF-8");

        Context context = new Context(Locale.getDefault());
        context.setVariable("time", formattedTime);
        context.setVariable("timezone", timezone);

        templateEngine.process("time", context, resp.getWriter());
    }

    private String getTimezoneFromCookie(HttpServletRequest req) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (COOKIE_NAME.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    private ZoneOffset parseZoneOffset(String timezone) {
        if ("UTC".equalsIgnoreCase(timezone)) {
            return ZoneOffset.UTC;
        }

        String normalized = timezone.toUpperCase().replace("UTC", "");
        if (normalized.matches("[+-]\\d{1,2}")) {
            int hours = Integer.parseInt(normalized);
            return ZoneOffset.ofHours(hours);
        }

        throw new IllegalArgumentException("Invalid timezone");
    }
}
