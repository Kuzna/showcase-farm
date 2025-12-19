package cz.kuzna.farm.demo.entrypoint.rest.logging.components;

import cz.kuzna.farm.demo.entrypoint.rest.logging.domain.MyContentCachingRequest;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static cz.kuzna.farm.demo.entrypoint.rest.logging.domain.RequestResponseLoggingConstants.NEW_LINE;

@Slf4j
@RequiredArgsConstructor
@Component
public class IncomingRequestLogger {

    public void log(MyContentCachingRequest cachedRequest) {

        var requestHeaders = parseRequestHeaders(cachedRequest);
        var requestParams = getRequestParams(cachedRequest);
        var requestBody = new String(cachedRequest.getBody(), StandardCharsets.UTF_8);

        final Cookie[] cookies = cachedRequest.getCookies();
        final boolean isCookiesSet = cookies != null && cookies.length > 0;

        var requestLogMessage = new StringBuilder()
            .append(cachedRequest.getMethod())
            .append(" ")
            .append(cachedRequest.getServletPath())
            .append(NEW_LINE)
            .append("Request:\n")
            .append("\tclientAddress: ")
            .append(cachedRequest.getRemoteAddr())
            .append(NEW_LINE)
            .append("\tprotocol: ")
            .append(cachedRequest.getProtocol())
            .append(NEW_LINE)
            .append("\tcontentType: ")
            .append(cachedRequest.getContentType())
            .append(NEW_LINE);

        requestLogMessage.append("\theaders:")
            .append(!requestHeaders.isBlank() ? NEW_LINE : "")
            .append(requestHeaders)
            .append(NEW_LINE);

        requestLogMessage.append("\tparameters:")
            .append(!requestParams.isBlank() ? NEW_LINE : "")
            .append(requestParams)
            .append(NEW_LINE)
            .append("\tcookies: ")
            .append(isCookiesSet ? NEW_LINE : "")
            .append(getRequestCookies(cookies))
            .append(NEW_LINE);

        requestLogMessage.append("\tbody:")
            .append(!requestBody.isBlank() ? NEW_LINE : "")
            .append(requestBody);

        log.debug(requestLogMessage.toString());
    }

    private String getRequestCookies(Cookie[] cookies) {

        if (cookies == null) {
            return "";
        }

        return Arrays.stream(cookies)
            .map(it -> "\t\t" + it.getName() + "=" + it.getValue() + " (maxAge=" + it.getMaxAge() + ")")
            .collect(Collectors.joining(NEW_LINE));
    }

    private String parseRequestHeaders(HttpServletRequest httpServletRequest) {

        var headerNames = httpServletRequest.getHeaderNames();

        if (headerNames == null) {
            return "";
        }

        var parsedHeaders = new HashMap<String, String>();

        while (headerNames.hasMoreElements()) {
            var headerKey = headerNames.nextElement();
            var headerValue = httpServletRequest.getHeader(headerKey);

            parsedHeaders.put(headerKey, headerValue);
        }

        return parsedHeaders.entrySet()
            .stream()
            .map(entry -> "\t\t" + entry.getKey() + "=" + entry.getValue())
            .collect(Collectors.joining(NEW_LINE));
    }

    private String getRequestParams(HttpServletRequest request) {

        Map<String, String> typesafeRequestMap = new HashMap<>();

        Enumeration<?> requestParamNames = request.getParameterNames();

        if (requestParamNames == null) {
            return "";
        }

        while (requestParamNames.hasMoreElements()) {
            String requestParamName = (String) requestParamNames.nextElement();
            var value = request.getParameter(requestParamName);
            typesafeRequestMap.put(requestParamName, value);
        }

        return typesafeRequestMap.entrySet()
            .stream()
            .map(entry -> "\t\t" + entry.getKey() + "=" + entry.getValue())
            .collect(Collectors.joining(NEW_LINE));
    }
}
