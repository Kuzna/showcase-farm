package cz.kuzna.farm.demo.entrypoint.rest.logging.domain;

import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;

@Getter
public class MyContentCachingResponse extends ContentCachingResponseWrapper {

    private String statusMessage;

    public MyContentCachingResponse(HttpServletResponse response) {

        super(response);
    }

    @Override
    public void sendError(int sc, String msg) throws IOException {

        statusMessage = msg;
        super.sendError(sc, msg);
    }

}
