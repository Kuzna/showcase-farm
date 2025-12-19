package cz.kuzna.farm.demo.entrypoint.rest.logging.filter;

import cz.kuzna.farm.demo.entrypoint.rest.logging.components.IncomingRequestLogger;
import cz.kuzna.farm.demo.entrypoint.rest.logging.components.OutgoingResponseLogger;
import cz.kuzna.farm.demo.entrypoint.rest.logging.domain.MyContentCachingRequest;
import cz.kuzna.farm.demo.entrypoint.rest.logging.domain.MyContentCachingResponse;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;

@Slf4j
@RequiredArgsConstructor
@Component
@Order(2)
public class HttpLoggingFilter implements Filter {

    private static final Set<String> EXCLUDED_ENDPOINTS = Set.of("/actuator/health", "/actuator/prometheus/");

    private final IncomingRequestLogger incomingRequestLogger;
    private final OutgoingResponseLogger outgoingResponseLogger;

    @Override
    public void doFilter(ServletRequest originalRequest, ServletResponse originalResponse, FilterChain filterChain)
        throws IOException,
            ServletException {

        var originalHttpServletRequest = (HttpServletRequest) originalRequest;

        if (EXCLUDED_ENDPOINTS.contains((originalHttpServletRequest).getRequestURI())) {
            filterChain.doFilter(originalRequest, originalResponse);
            return;
        }

        try {
            var cachedRequest = new MyContentCachingRequest(originalHttpServletRequest);
            var cachedResponse = new MyContentCachingResponse((HttpServletResponse) originalResponse);

            final long requestIncomingTime = System.currentTimeMillis();
            incomingRequestLogger.log(cachedRequest);

            filterChain.doFilter(cachedRequest, cachedResponse);

            final long responseOutgoingTime = System.currentTimeMillis();
            final long processingTime = responseOutgoingTime - requestIncomingTime;

            outgoingResponseLogger.log(cachedResponse, processingTime);

            cachedResponse.copyBodyToResponse(); // important!!!
        }
        catch (Exception ex) {
            log.error(ex.getMessage());
        }
    }
}
