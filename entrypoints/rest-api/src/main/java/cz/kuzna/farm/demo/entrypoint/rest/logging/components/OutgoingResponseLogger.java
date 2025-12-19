package cz.kuzna.farm.demo.entrypoint.rest.logging.components;

import cz.kuzna.farm.demo.entrypoint.rest.logging.domain.MyContentCachingResponse;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

import static cz.kuzna.farm.demo.entrypoint.rest.logging.domain.RequestResponseLoggingConstants.NEW_LINE;

@Slf4j
@RequiredArgsConstructor
@Component
public class OutgoingResponseLogger {

    public void log(MyContentCachingResponse cachedResponse, long processingTime) {

        var responseHeaders = parseResponseHeaders(cachedResponse);
        var responseBody = new String(cachedResponse.getContentAsByteArray(), StandardCharsets.UTF_8);

        var responseLogMessage = new StringBuilder()
            .append("Response (")
            .append(processingTime)
            .append("ms):\n")
            .append("\tstatus: ")
            .append(cachedResponse.getStatus())
            .append(NEW_LINE)
            .append("\tstatus_message: ")
            .append(cachedResponse.getStatusMessage())
            .append(NEW_LINE)
            .append("\tcontentType: ")
            .append(cachedResponse.getContentType())
            .append(NEW_LINE);

        responseLogMessage.append("\theaders:")
            .append(!responseHeaders.isBlank() ? NEW_LINE : "")
            .append(responseHeaders)
            .append(NEW_LINE);

        responseLogMessage.append("\tbody:")
            .append(!responseBody.isBlank() ? NEW_LINE : "")
            .append(responseBody);

        log.debug(responseLogMessage.toString());
    }

    private String parseResponseHeaders(HttpServletResponse httpServletResponse) {

        return httpServletResponse.getHeaderNames().stream().map(headerName -> {
            var headerValue = httpServletResponse.getHeader(headerName);
            return "\t\t" + headerName + "=" + (headerValue != null ? headerValue : "");
        }).collect(Collectors.joining(NEW_LINE));
    }
}
