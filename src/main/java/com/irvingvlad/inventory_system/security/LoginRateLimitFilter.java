package com.irvingvlad.inventory_system.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Limita los intentos fallidos de login por IP: maximo 5 fallos por minuto.
 * Pasado el limite responde 429 sin evaluar la contrasena.
 * Los contadores viven en memoria (no se comparten entre instancias).
 */
@Component
public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_FALLOS = 5;
    private static final long VENTANA_MS = 60_000;
    private static final int MAX_IPS = 10_000;

    private final Map<String, Deque<Long>> fallosPorIp = new ConcurrentHashMap<>();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        boolean esLogin = "POST".equals(request.getMethod())
                && "/api/auth/login".equals(request.getRequestURI());
        return !esLogin;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String ip = request.getRemoteAddr();
        long ahora = System.currentTimeMillis();

        if (fallosPorIp.size() > MAX_IPS) {
            fallosPorIp.clear();
        }

        Deque<Long> fallos = fallosPorIp.computeIfAbsent(ip, k -> new ConcurrentLinkedDeque<>());
        descartarFallosViejos(fallos, ahora);

        if (fallos.size() >= MAX_FALLOS) {
            response.setStatus(429);
            response.setHeader("Retry-After", "60");
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"status\":429,\"mensaje\":\"Demasiados intentos fallidos. Intenta de nuevo en un minuto.\"}");
            return;
        }

        chain.doFilter(request, response);

        if (response.getStatus() == HttpServletResponse.SC_UNAUTHORIZED) {
            fallos.addLast(ahora);
        } else if (response.getStatus() == HttpServletResponse.SC_OK) {
            fallosPorIp.remove(ip);
        }
    }

    private void descartarFallosViejos(Deque<Long> fallos, long ahora) {
        Long primero = fallos.peekFirst();
        while (primero != null && ahora - primero > VENTANA_MS) {
            fallos.pollFirst();
            primero = fallos.peekFirst();
        }
    }
}
