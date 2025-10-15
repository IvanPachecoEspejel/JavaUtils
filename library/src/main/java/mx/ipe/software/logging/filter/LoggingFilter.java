package mx.ipe.software.logging.filter;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

import org.slf4j.MDC;

import mx.ipe.software.utils.Constants;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

public class LoggingFilter implements Filter, Constants{

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            HttpServletRequest httpRequest = (HttpServletRequest) request;

            //Gets Request ID
            String requestId = httpRequest.getHeader("X-Request-Id");
            if (requestId == null || requestId.isEmpty()) {
                requestId = UUID.nameUUIDFromBytes(Instant.now().toString().getBytes()).toString();
            }

            // Guarda en el MDC
            MDC.put(LOGGIG_FILTER_REQUEST_ID_NAME, requestId);

            chain.doFilter(request, response);
        } finally {
            // Limpia al terminar para evitar fugas entre hilos
            MDC.remove(LOGGIG_FILTER_REQUEST_ID_NAME);
        }
    }

}
