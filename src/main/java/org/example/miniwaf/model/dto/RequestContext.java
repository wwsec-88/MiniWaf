package org.example.miniwaf.model.dto;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.multipart.Attribute;
import io.netty.handler.codec.http.multipart.FileUpload;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;
import io.netty.handler.codec.http.multipart.InterfaceHttpData;
import io.netty.util.CharsetUtil;
import org.example.miniwaf.util.SmartDecoder;

import java.util.*;

public class RequestContext {
    public String uri;
    public String query;
    public String body;
    public String rawBody;
    public String headers;
    public String cookies;
    public String filename;
    public String userAgent;
    public String contentType;
    public String method;

    public Map<String, List<String>> getParams = new HashMap<>();
    public Map<String, List<String>> postParams = new HashMap<>();
    public Map<String, List<String>> allParams = new HashMap<>();
    public List<FileMeta> uploadedFiles = new ArrayList<>();
    public Map<String, String> allFields = new HashMap<>();

    public static class FileMeta {
        public String fieldName;
        public String originalFilename;
        public String extension;
        public String mimeType;

        public FileMeta(String fieldName, String originalFilename, String extension, String mimeType) {
            this.fieldName = fieldName;
            this.originalFilename = originalFilename;
            this.extension = extension;
            this.mimeType = mimeType;
        }
    }

    public RequestContext(FullHttpRequest request) {
        this.method = request.method().name();
        String[] parts = request.uri().split("\\?", 2);
        this.uri = parts[0];
        this.query = parts.length > 1 ? parts[1] : "";

        this.headers = SmartDecoder.getRawHeaders(request.headers());
        this.cookies = request.headers().get("Cookie");
        this.userAgent = request.headers().get(HttpHeaderNames.USER_AGENT);
        this.contentType = request.headers().get(HttpHeaderNames.CONTENT_TYPE);
        this.rawBody = request.content().toString(CharsetUtil.UTF_8);

        if (uri.isEmpty() || uri.equals("/")) {
            this.filename = "";
        } else {
            String[] segments = uri.split("/");
            this.filename = segments[segments.length - 1];
        }

        // GET 参数
        safeParseParams(this.query, this.getParams);

        // POST / PUT
        if ("POST".equalsIgnoreCase(this.method) || "PUT".equalsIgnoreCase(this.method)) {
            if (contentType != null) {
                if (contentType.startsWith("application/x-www-form-urlencoded")) {
                    this.body = rawBody;
                    safeParseParams(this.body, this.postParams);
                } else if (contentType.startsWith("multipart/form-data")) {
                    this.body = "";
                    parseMultipart(request);
                } else if (contentType.startsWith("application/json")) {
                    this.body = rawBody;
                    parseJsonParams(this.body, this.postParams);
                } else {
                    this.body = rawBody;
                }
            } else {
                this.body = rawBody;
            }
        } else {
            this.body = rawBody;
        }

        // 合并 GET + POST 为 allParams
        this.allParams.putAll(getParams);
        postParams.forEach((k, v) ->
                this.allParams.merge(k, v, (oldList, newList) -> {
                    oldList.addAll(newList);
                    return oldList;
                })
        );

        buildAllFields();
    }

    private void safeParseParams(String paramStr, Map<String, List<String>> paramMap) {
        if (paramStr == null || paramStr.isEmpty()) return;
        try {
            String[] pairs = paramStr.split("&");
            for (String pair : pairs) {
                if (pair.trim().isEmpty()) continue;
                String[] kv = pair.split("=", 2);
                String key = kv[0];
                String value = kv.length > 1 ? kv[1] : "";
                paramMap.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
            }
        } catch (Exception e) {
            // 忽略解析异常
        }
    }

    private void parseJsonParams(String jsonStr, Map<String, List<String>> paramMap) {
        try {
            Map<String, Object> jsonMap = JSON.parseObject(jsonStr);
            for (Map.Entry<String, Object> entry : jsonMap.entrySet()) {
                paramMap.computeIfAbsent(entry.getKey(), k -> new ArrayList<>())
                        .add(String.valueOf(entry.getValue()));
            }
        } catch (JSONException e) {
            // 忽略
        }
    }

    private void parseMultipart(FullHttpRequest request) {
        try {
            HttpPostRequestDecoder decoder = new HttpPostRequestDecoder(request);
            for (InterfaceHttpData data : decoder.getBodyHttpDatas()) {
                if (data.getHttpDataType() == InterfaceHttpData.HttpDataType.FileUpload) {
                    FileUpload fileUpload = (FileUpload) data;
                    String filename = fileUpload.getFilename();
                    String ext = "";
                    if (filename != null && filename.contains(".")) {
                        ext = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
                    }
                    uploadedFiles.add(new FileMeta(
                            fileUpload.getName(),
                            filename,
                            ext,
                            fileUpload.getContentType()
                    ));
                } else if (data.getHttpDataType() == InterfaceHttpData.HttpDataType.Attribute) {
                    Attribute attribute = (Attribute) data;
                    String name = attribute.getName();
                    String value = attribute.getValue();
                    postParams.computeIfAbsent(name, k -> new ArrayList<>()).add(value);
                }
            }
            decoder.destroy();
        } catch (Exception e) {
            // 忽略
        }
    }

    private void buildAllFields() {
        allFields.put("uri", uri);
        // 原始 query 串参与检测：载荷藏在参数名/完整 query 中也能被 query 类规则命中
        allFields.put("query", this.query == null ? "" : this.query);
        allFields.put("request_body", body == null ? "" : body);
        allFields.put("request_headers", headers);
        allFields.put("request_cookies", cookies == null ? "" : cookies);
        allFields.put("request_filename", filename);
        allFields.put("user_agent", userAgent == null ? "" : userAgent);
        allFields.put("http_method", method);
        allFields.put("content_type", contentType == null ? "" : contentType);

        if (!uploadedFiles.isEmpty()) {
            List<String> exts = new ArrayList<>();
            for (FileMeta f : uploadedFiles) {
                exts.add(f.extension);
            }
            allFields.put("uploaded_file_exts", String.join(",", exts));
        }
    }
}
