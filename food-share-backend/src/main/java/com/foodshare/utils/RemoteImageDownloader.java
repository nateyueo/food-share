package com.foodshare.utils;

import com.foodshare.common.BusinessException;
import com.foodshare.common.ResultCode;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import org.apache.commons.io.FilenameUtils;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

@Component
public class RemoteImageDownloader {

    private static final int MAX_IMAGE_BYTES = 5 * 1024 * 1024;
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);
    private static final List<String> SUPPORTED_EXTENSIONS = List.of("jpg", "jpeg", "png", "webp", "gif");

    private final HttpClient httpClient = HttpClient.newBuilder()
        .followRedirects(HttpClient.Redirect.NORMAL)
        .connectTimeout(REQUEST_TIMEOUT)
        .build();

    public RemoteImage download(String imageUrl) {
        URI uri = parseUri(imageUrl);
        HttpRequest request = HttpRequest.newBuilder(uri).GET().timeout(REQUEST_TIMEOUT).build();
        HttpResponse<byte[]> response = sendRequest(request);
        validateStatus(response.statusCode());
        String contentType = response.headers().firstValue("Content-Type").orElse("");
        validateContentType(contentType);
        byte[] body = response.body();
        validateSize(body);
        return new RemoteImage(body, resolveExtension(uri, contentType));
    }

    private URI parseUri(String imageUrl) {
        try {
            URI uri = new URI(imageUrl);
            String scheme = uri.getScheme();
            if (scheme == null || (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme))) {
                throw invalidUrl();
            }
            return uri;
        } catch (URISyntaxException exception) {
            throw invalidUrl();
        }
    }

    private HttpResponse<byte[]> sendRequest(HttpRequest request) {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
        } catch (Exception exception) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "远程图片下载失败");
        }
    }

    private void validateStatus(int statusCode) {
        if (statusCode < 200 || statusCode >= 300) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "远程图片地址不可访问");
        }
    }

    private void validateContentType(String contentType) {
        if (!contentType.toLowerCase().startsWith(MediaType.IMAGE_JPEG_VALUE)
            && !contentType.toLowerCase().startsWith(MediaType.IMAGE_PNG_VALUE)
            && !contentType.toLowerCase().startsWith(MediaType.IMAGE_GIF_VALUE)
            && !contentType.toLowerCase().startsWith("image/webp")) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "仅支持 JPG、PNG、GIF、WEBP 图片");
        }
    }

    private void validateSize(byte[] body) {
        if (body == null || body.length == 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "远程图片内容为空");
        }
        if (body.length > MAX_IMAGE_BYTES) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "远程图片不能超过 5MB");
        }
    }

    private String resolveExtension(URI uri, String contentType) {
        String extension = FilenameUtils.getExtension(uri.getPath());
        if (isSupportedExtension(extension)) {
            return extension.toLowerCase();
        }
        if (contentType.toLowerCase().startsWith(MediaType.IMAGE_JPEG_VALUE)) {
            return "jpg";
        }
        if (contentType.toLowerCase().startsWith(MediaType.IMAGE_PNG_VALUE)) {
            return "png";
        }
        if (contentType.toLowerCase().startsWith(MediaType.IMAGE_GIF_VALUE)) {
            return "gif";
        }
        return "webp";
    }

    private boolean isSupportedExtension(String extension) {
        return extension != null && SUPPORTED_EXTENSIONS.contains(extension.toLowerCase());
    }

    private BusinessException invalidUrl() {
        return new BusinessException(ResultCode.BAD_REQUEST, "请输入有效的图片 URL");
    }

    public record RemoteImage(byte[] bytes, String extension) {
    }
}