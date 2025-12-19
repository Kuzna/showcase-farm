package cz.kuzna.farm.demo.entrypoint.rest.logging.domain;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import org.apache.commons.io.IOUtils;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

@Getter
public class MyContentCachingRequest extends ContentCachingRequestWrapper {

    private byte[] body;

    public MyContentCachingRequest(HttpServletRequest request) {

        super(request, 0);
        super.getParameterMap(); // init cache in ContentCachingRequestWrapper
        body = super.getContentAsByteArray(); // first option for application/x-www-form-urlencoded
        if (body.length == 0) {
            try {
                body = IOUtils.toByteArray(super.getInputStream()); // second option for other body formats
            }
            catch (IOException ex) {
                body = new byte[0];
            }
        }
    }

    @Override
    public ServletInputStream getInputStream() {

        return new DelegatingServletInputStream(new ByteArrayInputStream(body));
    }

    @Override
    public BufferedReader getReader() throws IOException {

        return new BufferedReader(new InputStreamReader(getInputStream(), getCharacterEncoding()));
    }

    private static class DelegatingServletInputStream extends ServletInputStream {

        private final InputStream sourceStream;

        private boolean finished = false;

        /**
         * Create a DelegatingServletInputStream for the given source stream.
         *
         * @param sourceStream the source stream (never {@code null})
         */
        public DelegatingServletInputStream(InputStream sourceStream) {

            this.sourceStream = sourceStream;
        }

        @Override
        public int read() throws IOException {

            int data = this.sourceStream.read();
            if (data == -1) {
                this.finished = true;
            }
            return data;
        }

        @Override
        public int available() throws IOException {

            return this.sourceStream.available();
        }

        @Override
        public void close() throws IOException {

            super.close();
            this.sourceStream.close();
        }

        @Override
        public boolean isFinished() {

            return this.finished;
        }

        @Override
        public boolean isReady() {

            return true;
        }

        @Override
        public void setReadListener(ReadListener readListener) {

            throw new UnsupportedOperationException();
        }
    }
}
