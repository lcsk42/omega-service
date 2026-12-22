package com.lcsk42.biz.file.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lcsk42.biz.file.common.enums.BizSourceEnum;
import com.lcsk42.biz.file.common.exception.FileBizErrorCode;
import com.lcsk42.biz.file.mapper.FileMapper;
import com.lcsk42.biz.file.model.dto.FileMetadataDTO;
import com.lcsk42.biz.file.model.dto.FileQueryDTO;
import com.lcsk42.biz.file.model.po.FilePO;
import com.lcsk42.biz.file.service.FileService;
import com.lcsk42.frameworks.starter.common.util.IdUtil;
import com.lcsk42.frameworks.starter.convention.errorcode.FileErrorCode;
import com.lcsk42.frameworks.starter.convention.exception.ServiceException;
import com.lcsk42.frameworks.starter.database.mybatisplus.service.impl.ServiceImpl;
import com.lcsk42.frameworks.starter.file.core.config.FileUploadProperties;
import com.lcsk42.frameworks.starter.web.util.ServletUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl extends ServiceImpl<FileMapper, FilePO>
        implements FileService {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;
    private static final int MAX_FILE_NAME_LENGTH = 255;
    private static final Duration MAX_DOWNLOAD_SIGNATURE_DURATION = Duration.ofHours(24);
    private static final Duration MAX_UPLOAD_SIGNATURE_DURATION = Duration.ofHours(1);

    private static final Set<String> BLOCKED_EXTENSIONS = Set.of(
            "html", "htm", "xhtml", "shtml", "shtm", "svg", "svgz", "xml", "xsl", "xslt",
            "js", "mjs", "jsp", "jspx", "php", "phtml", "php5", "asp", "aspx", "ashx",
            "exe", "dll", "bat", "cmd", "com", "scr", "msi", "sh", "bash", "zsh", "ps1",
            "vbs", "vbe", "jar", "war", "ear", "class", "ipa", "apk", "dmg");

    private static final Set<String> PUBLIC_ALLOWED_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "gif", "webp", "bmp",
            "pdf", "txt", "csv", "md",
            "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            "mp3", "wav", "ogg", "mp4", "webm", "mov");

    private final com.lcsk42.frameworks.starter.file.core.service.FileService fileService;

    private final FileUploadProperties fileUploadProperties;

    @Override
    public FilePO upload(MultipartFile file,
            BizSourceEnum bizSource,
            Boolean publicRead,
            String batchId,
            Long id,
            String fileName) {
        validateUploadFile(file);
        boolean isPublic = Boolean.TRUE.equals(publicRead);
        String safeFileName = validateFileName(fileName, isPublic);
        validateIdNotExists(id);

        String path;
        String bucketName = getBucketName(isPublic);
        try {
            path = fileService.uploadFile(
                    file.getInputStream(),
                    safeFileName,
                    bucketName);
        } catch (IOException e) {
            throw new ServiceException(FileErrorCode.FILE_IO_EXCEPTION);
        }

        FilePO filePO = FilePO.builder()
                .id(id)
                .fileName(safeFileName)
                .fileSize(file.getSize())
                .bucketName(bucketName)
                .filePath(path)
                .fileType(FilenameUtils.getExtension(safeFileName))
                .fileUploadType(fileUploadProperties.getFileUploadType())
                .bizSource(bizSource)
                .publicRead(isPublic)
                .batchId(StringUtils.isBlank(batchId) ? IdUtil.generateStandardUuid() : batchId)
                .build();

        save(filePO);
        return filePO;
    }

    @Override
    public FilePO uploadTempFile(MultipartFile file, String batchId) {
        validateUploadFile(file);
        String fileName = StringUtils.defaultIfBlank(file.getOriginalFilename(), file.getName());
        String safeFileName = validateFileName(fileName, false);
        String path;
        try {
            path = fileService.uploadTemporaryFile(file.getInputStream(), safeFileName);
        } catch (IOException e) {
            throw new ServiceException(FileErrorCode.FILE_IO_EXCEPTION);
        }
        FilePO filePO = FilePO.builder()
                .id(IdUtil.getSnowflakeNextId())
                .fileName(safeFileName)
                .fileSize(file.getSize())
                .bucketName(fileUploadProperties.getBucketName())
                .filePath(path)
                .fileType(FilenameUtils.getExtension(safeFileName))
                .fileUploadType(fileUploadProperties.getFileUploadType())
                .bizSource(BizSourceEnum.DEFAULT)
                .publicRead(false)
                .batchId(StringUtils.isBlank(batchId) ? IdUtil.generateStandardUuid() : batchId)
                .build();

        save(filePO);
        return filePO;
    }

    @Override
    public Optional<FilePO> getById(Long id) {
        return lambdaQuery()
                .eq(FilePO::getId, id)
                .oneOpt();
    }

    @Override
    public Page<FilePO> page(FileQueryDTO query) {
        long current = query.getCurrent() == null ? 1L : query.getCurrent();
        long size = query.getSize() == null ? 10L : query.getSize();
        return lambdaQuery()
                .eq(query.getId() != null, FilePO::getId, query.getId())
                .eq(StringUtils.isNotBlank(query.getBatchId()), FilePO::getBatchId,
                        StringUtils.trim(query.getBatchId()))
                .orderByDesc(FilePO::getCreateTime)
                .orderByDesc(FilePO::getId)
                .page(new Page<>(current, size));
    }

    @Override
    public List<FilePO> listByBatchId(String batchId) {
        return lambdaQuery()
                .eq(FilePO::getBatchId, batchId)
                .orderByDesc(FilePO::getCreateTime)
                .list();
    }

    @Override
    public Boolean deleteById(Long id) {
        FilePO filePO = getById(id).orElse(null);
        if (filePO == null) {
            return Boolean.FALSE;
        }
        deleteStoredObject(filePO);
        return lambdaUpdate()
                .eq(FilePO::getId, id)
                .remove();
    }

    @Override
    public Boolean deleteByBatchId(String batchId) {
        List<FilePO> filePOList = listByBatchId(batchId);
        if (filePOList.isEmpty()) {
            return Boolean.FALSE;
        }
        for (FilePO filePO : filePOList) {
            deleteStoredObject(filePO);
        }
        return lambdaUpdate()
                .eq(FilePO::getBatchId, batchId)
                .remove();
    }

    @Override
    public void download(Long id, HttpServletResponse response) {
        FilePO filePO = getById(id)
                .orElseThrow(FileErrorCode.FILE_NOT_FOUND::toServiceException);

        try (InputStream inputStream = fileService.downloadFile(
                filePO.getFilePath(), filePO.getBucketName())) {
            String downloadName = FilenameUtils.getName(filePO.getFileName());
            if (StringUtils.isBlank(downloadName)) {
                downloadName = "download";
            }
            ServletUtil.write(response, inputStream, downloadName,
                    MediaType.APPLICATION_OCTET_STREAM_VALUE);
        } catch (IOException e) {
            // 注意：如果 response 已经开始写入，这里抛异常可能无效
            throw FileErrorCode.FILE_IO_EXCEPTION.toServiceException();
        }
    }

    @Override
    public URL generatePreSignedDownloadUrl(Long id, Duration signatureDuration) {
        validateSignatureDuration(signatureDuration, MAX_DOWNLOAD_SIGNATURE_DURATION);
        FilePO filePO = getById(id)
                .orElseThrow(FileErrorCode.FILE_NOT_FOUND::toServiceException);
        return fileService.generatePreSignedDownloadUrl(
                filePO.getFilePath(),
                filePO.getBucketName(),
                signatureDuration);
    }

    @Override
    public URL generatePreSignedUploadUrl(BizSourceEnum bizSource,
            Boolean publicRead,
            String batchId,
            Long id,
            String fileName,
            Duration signatureDuration) {
        validateSignatureDuration(signatureDuration, MAX_UPLOAD_SIGNATURE_DURATION);
        boolean isPublic = Boolean.TRUE.equals(publicRead);
        String safeFileName = validateFileName(fileName, isPublic);
        Long fileId = Objects.nonNull(id) ? id : IdUtil.getSnowflakeNextId();
        validateIdNotExists(fileId);

        String path = fileService.buildKey(safeFileName, false);
        String bucketName = getBucketName(isPublic);

        FilePO filePO = FilePO.builder()
                .id(fileId)
                .fileName(safeFileName)
                .fileSize(0L)
                .bucketName(bucketName)
                .filePath(path)
                .fileType(FilenameUtils.getExtension(safeFileName))
                .fileUploadType(fileUploadProperties.getFileUploadType())
                .bizSource(bizSource)
                .publicRead(isPublic)
                .batchId(StringUtils.isBlank(batchId) ? IdUtil.generateStandardUuid() : batchId)
                .build();
        save(filePO);

        try {
            return fileService.generatePreSignedUploadUrl(path, bucketName, signatureDuration);
        } catch (RuntimeException e) {
            lambdaUpdate()
                    .eq(FilePO::getId, fileId)
                    .remove();
            throw e;
        }
    }

    @Override
    public FilePO updateFileMetadata(FileMetadataDTO fileMetadataDTO) {
        if (fileMetadataDTO == null || fileMetadataDTO.getId() == null) {
            throw FileErrorCode.FILE_ID_INVALID.toServiceException();
        }
        Long fileId = fileMetadataDTO.getId();
        FilePO filePO = getById(fileId)
                .orElseThrow(FileErrorCode.FILE_NOT_FOUND::toServiceException);

        String newName = null;
        if (StringUtils.isNotBlank(fileMetadataDTO.getName())) {
            newName = validateFileName(fileMetadataDTO.getName(),
                    Boolean.TRUE.equals(filePO.getPublicRead()));
        }
        if (fileMetadataDTO.getSize() != null) {
            validateFileSize(fileMetadataDTO.getSize());
        }
        if (newName == null && fileMetadataDTO.getSize() == null) {
            return filePO;
        }

        lambdaUpdate()
                .set(newName != null, FilePO::getFileName, newName)
                .set(newName != null, FilePO::getFileType,
                        newName == null ? null : FilenameUtils.getExtension(newName))
                .set(fileMetadataDTO.getSize() != null, FilePO::getFileSize,
                        fileMetadataDTO.getSize())
                .eq(FilePO::getId, fileId)
                .update();
        return getById(fileId).orElse(filePO);
    }

    private void validateUploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw FileErrorCode.FILE_IS_EMPTY.toServiceException();
        }
        validateFileSize(file.getSize());
    }

    private void validateFileSize(long fileSize) {
        if (fileSize == 0) {
            throw FileErrorCode.FILE_IS_EMPTY.toServiceException();
        }
        if (fileSize < 0 || fileSize > MAX_FILE_SIZE_BYTES) {
            throw FileErrorCode.FILE_SIZE_EXCEEDED.toServiceException();
        }
    }

    private String validateFileName(String fileName, boolean publicRead) {
        if (StringUtils.isBlank(fileName)) {
            throw FileErrorCode.FILE_NAME_ILLEGAL.toServiceException();
        }
        String normalized = FilenameUtils.getName(fileName.trim());
        if (StringUtils.isBlank(normalized)
                || ".".equals(normalized)
                || "..".equals(normalized)
                || normalized.length() > MAX_FILE_NAME_LENGTH
                || normalized.contains("/")
                || normalized.contains("\\")
                || normalized.chars().anyMatch(Character::isISOControl)) {
            throw FileErrorCode.FILE_NAME_ILLEGAL.toServiceException();
        }
        String extension = FilenameUtils.getExtension(normalized).toLowerCase(Locale.ROOT);
        if (StringUtils.isBlank(extension)) {
            throw FileErrorCode.FILE_EXTENSION_MISSING.toServiceException();
        }
        if (BLOCKED_EXTENSIONS.contains(extension)) {
            throw FileErrorCode.FILE_TYPE_NOT_ALLOWED.toServiceException();
        }
        if (publicRead && !PUBLIC_ALLOWED_EXTENSIONS.contains(extension)) {
            throw FileErrorCode.FILE_TYPE_NOT_ALLOWED.toServiceException();
        }
        return normalized;
    }

    private void validateSignatureDuration(Duration signatureDuration, Duration maxDuration) {
        if (signatureDuration == null
                || signatureDuration.isZero()
                || signatureDuration.isNegative()
                || signatureDuration.compareTo(maxDuration) > 0) {
            throw FileBizErrorCode.INVALID_SIGNATURE_DURATION.toServiceException();
        }
    }

    private void validateIdNotExists(Long id) {
        if (id != null && getById(id).isPresent()) {
            throw FileErrorCode.FILE_ALREADY_EXISTS.toServiceException();
        }
    }

    private void deleteStoredObject(FilePO filePO) {
        if (StringUtils.isBlank(filePO.getFilePath())) {
            return;
        }
        try {
            fileService.deleteFile(filePO.getFilePath(), filePO.getBucketName());
        } catch (RuntimeException e) {
            log.error("删除文件存储对象失败, id={}, path={}", filePO.getId(), filePO.getFilePath(), e);
            throw FileErrorCode.FILE_DELETE_FAILED.toServiceException();
        }
    }

    private String getBucketName(boolean publicRead) {
        return publicRead ? fileUploadProperties.getExtra().getPublicBucketName()
                : fileUploadProperties.getBucketName();
    }
}
