package com.zwnsyw.zwwwspringbootbasetemplate.controller;

import com.zwnsyw.zwwwspringbootbasetemplate.common.response.BaseResponse;
import com.zwnsyw.zwwwspringbootbasetemplate.common.response.ResultUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.security.utils.SecurityUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ErrorCode;
import com.zwnsyw.zwwwspringbootbasetemplate.exception.ThrowUtils;
import com.zwnsyw.zwwwspringbootbasetemplate.model.entity.Post;
import com.zwnsyw.zwwwspringbootbasetemplate.service.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
@Tag(name = "文件上传", description = "文件上传接口")
public class FileController {

    private final PostService postService;

    @Value("${forum.upload.path:./uploads}")
    private String uploadPath;

    @Value("${forum.upload.max-size:10485760}")
    private long maxFileSize;

    @PostMapping("/upload")
    @Operation(summary = "上传文件", description = "上传文件（图片/附件），可选关联帖子ID")
    public BaseResponse<Map<String, Object>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "postId", required = false) Long postId) {
        if (file.isEmpty()) {
            return ResultUtils.error(40000, "file is empty", "文件为空");
        }
        if (file.getSize() > maxFileSize) {
            return ResultUtils.error(40000, "file too large", "文件过大，最大 " + (maxFileSize / 1048576) + "MB");
        }

        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        Path dir = Paths.get(uploadPath, dateDir);
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            return ResultUtils.error(50000, "upload failed", "创建目录失败");
        }

        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf("."));
        }
        String storedName = UUID.randomUUID().toString().replace("-", "") + ext;
        Path target = dir.resolve(storedName);

        try {
            file.transferTo(target.toFile());
        } catch (IOException e) {
            return ResultUtils.error(50000, "upload failed", "文件写入失败");
        }

        String fileUrl = "/uploads/" + dateDir + "/" + storedName;
        String fileType = getFileType(ext);

        Map<String, Object> result = new HashMap<>();
        result.put("fileName", originalName);
        result.put("fileUrl", fileUrl);
        result.put("fileSize", file.getSize());
        result.put("fileType", fileType);

        if (postId != null) {
            Long userId = SecurityUtils.requireUserId();
            Post post = postService.getById(postId);
            ThrowUtils.throwIfNull(post, ErrorCode.POST_NOT_FOUND);
            ThrowUtils.throwIf(!post.getUserId().equals(userId),
                    ErrorCode.POST_PERMISSION_DENIED);
            Long attachmentId = postService.addAttachment(postId, originalName, fileUrl, file.getSize(), fileType);
            result.put("attachmentId", attachmentId);
        }

        return ResultUtils.success(result);
    }

    private String getFileType(String ext) {
        switch (ext.toLowerCase()) {
            case ".jpg": case ".jpeg": case ".png": case ".gif": case ".webp": case ".svg":
                return "image";
            case ".pdf":
                return "pdf";
            case ".zip": case ".rar": case ".7z": case ".tar": case ".gz":
                return "zip";
            case ".doc": case ".docx":
                return "doc";
            case ".xls": case ".xlsx":
                return "xls";
            default:
                return "other";
        }
    }
}
