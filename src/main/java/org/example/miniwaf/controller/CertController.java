package org.example.miniwaf.controller;

import org.example.miniwaf.model.dto.ApiResponse;
import org.example.miniwaf.model.entity.CertInfo;
import org.example.miniwaf.service.impl.CertService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cert")
public class CertController {

    private final CertService certService;

    public CertController(CertService certService) {
        this.certService = certService;
    }

    @GetMapping("/list")
    public ApiResponse<List<CertInfo>> list(){
        return ApiResponse.success(certService.listAll());
    }

    @PostMapping("/upload")
    public ApiResponse<Map<String,Object>> upload(@RequestParam("file") MultipartFile file){
        if (file.isEmpty()) return ApiResponse.error("未选择文件");
        String original = StringUtils.cleanPath(file.getOriginalFilename());
        if (!original.toLowerCase().endsWith(".crt")) return ApiResponse.error("仅支持 .crt");
        if (original.contains("..")) return ApiResponse.error("非法文件名");
        String contentType = file.getContentType();
        // 放宽 MIME 校验，部分系统类型不一致
        if (contentType != null && !contentType.toLowerCase().contains("cert") && !contentType.toLowerCase().contains("x-x509")) {
            return ApiResponse.error("证书类型不正确");
        }
        String uploadDirPath = System.getProperty("user.dir") + "/uploads/certs";
        File uploadDir = new File(uploadDirPath);
        if (!uploadDir.exists()) uploadDir.mkdirs();
        String unique = System.currentTimeMillis() + "_" + original;
        try{
            File dest = new File(uploadDir, unique);
            file.transferTo(dest);
            CertInfo cert = new CertInfo();
            cert.setFileName(original);
            cert.setFilePath("uploads/certs/"+unique);
            cert.setFileSize(dest.length());
            cert.setCreatedAt(System.currentTimeMillis());
            certService.insert(cert);
            Map<String,Object> resp = new HashMap<>();
            resp.put("certId", cert.getCertId());
            resp.put("fileName", cert.getFileName());
            resp.put("path", cert.getFilePath());
            return ApiResponse.success(resp);
        }catch(IOException e){
            return ApiResponse.error("保存失败: "+e.getMessage());
        }
    }

    @GetMapping("/delete")
    public ApiResponse<String> delete(@RequestParam("certId") Integer certId){
        if (certId == null) return ApiResponse.error("certId 不能为空");
        int n = certService.delete(certId);
        if (n>0) return ApiResponse.success("已删除");
        return ApiResponse.error("删除失败");
    }
}


