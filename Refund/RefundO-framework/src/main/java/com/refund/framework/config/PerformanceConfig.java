package com.refund.framework.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

/**
 * 性能优化配置
 * 包括响应压缩、静态资源缓存等
 */
@Configuration
public class PerformanceConfig {

    /**
     * GZIP压缩过滤器
     * 压缩响应内容，减少网络传输时间
     */
    @Bean
    public FilterRegistrationBean<GzipFilter> gzipFilterRegistration() {
        FilterRegistrationBean<GzipFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new GzipFilter());
        registration.addUrlPatterns("/*");
        registration.setName("GZIP Filter");
        registration.setOrder(1);
        return registration;
    }

    /**
     * GZIP压缩过滤器实现
     */
    public static class GzipFilter extends OncePerRequestFilter {

        private static final String GZIP = "gzip";

        @Override
        protected void doFilterInternal(HttpServletRequest request,
                                       HttpServletResponse response,
                                       FilterChain filterChain)
                throws ServletException, IOException {

            String acceptEncoding = request.getHeader("Accept-Encoding");

            if (acceptEncoding != null && acceptEncoding.contains(GZIP)) {
                // 客户端支持GZIP压缩
                response.setHeader("Content-Encoding", GZIP);

                // 使用自定义的响应包装器
                GzipResponseWrapper gzipResponse = new GzipResponseWrapper(response);
                try {
                    filterChain.doFilter(request, gzipResponse);
                    gzipResponse.finish();
                } finally {
                    gzipResponse.close();
                }
            } else {
                // 客户端不支持GZIP，正常处理
                filterChain.doFilter(request, response);
            }
        }

        @Override
        protected boolean shouldNotFilter(HttpServletRequest request) {
            // 不压缩小文件和已经是压缩格式的文件
            String path = request.getRequestURI();
            return path.endsWith(".jpg") ||
                   path.endsWith(".jpeg") ||
                   path.endsWith(".png") ||
                   path.endsWith(".gif") ||
                   path.endsWith(".zip") ||
                   path.endsWith(".gz") ||
                   path.endsWith(".mp4") ||
                   path.endsWith(".mp3");
        }
    }

    /**
     * GZIP响应包装器
     */
    private static class GzipResponseWrapper extends javax.servlet.http.HttpServletResponseWrapper {

        private GZIPOutputStream gzipOutputStream;
        private javax.servlet.ServletOutputStream outputStream;

        public GzipResponseWrapper(HttpServletResponse response) throws IOException {
            super(response);
            response.setHeader("Content-Encoding", "gzip");
        }

        @Override
        public javax.servlet.ServletOutputStream getOutputStream() throws IOException {
            if (outputStream == null) {
                outputStream = new javax.servlet.ServletOutputStream() {
                    private final GZIPOutputStream gzip = new GZIPOutputStream(getResponse().getOutputStream());

                    @Override
                    public boolean isReady() {
                        return true;
                    }

                    @Override
                    public void setWriteListener(javax.servlet.WriteListener writeListener) {
                    }

                    @Override
                    public void write(int b) throws IOException {
                        gzip.write(b);
                    }

                    @Override
                    public void write(byte[] b) throws IOException {
                        gzip.write(b);
                    }

                    @Override
                    public void write(byte[] b, int off, int len) throws IOException {
                        gzip.write(b, off, len);
                    }

                    @Override
                    public void flush() throws IOException {
                        gzip.flush();
                    }

                    @Override
                    public void close() throws IOException {
                        gzip.close();
                    }
                };
            }
            return outputStream;
        }

        public void finish() throws IOException {
            if (outputStream != null) {
                outputStream.flush();
            }
        }

        public void close() throws IOException {
            if (outputStream != null) {
                outputStream.close();
            }
        }

        @Override
        public void flushBuffer() throws IOException {
            if (outputStream != null) {
                outputStream.flush();
            }
            super.flushBuffer();
        }
    }
}
