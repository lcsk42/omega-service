package com.lcsk42.biz.file.service.impl;

import com.lcsk42.biz.file.common.enums.BizSourceEnum;
import com.lcsk42.biz.file.common.exception.FileBizErrorCode;
import com.lcsk42.frameworks.starter.convention.errorcode.FileErrorCode;
import com.lcsk42.frameworks.starter.convention.exception.AbstractException;
import com.lcsk42.frameworks.starter.file.core.config.FileUploadProperties;
import com.lcsk42.frameworks.starter.file.core.service.FileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class FileServiceImplTest {

    private FileServiceImpl fileService;

    @BeforeEach
    void setUp() {
        FileService frameworkFileService = mock(FileService.class);
        FileUploadProperties properties = new FileUploadProperties();
        properties.setBucketName("private-bucket");
        properties.setExtra(
                new FileUploadProperties.Extra().setPublicBucketName("public-bucket"));
        fileService = new FileServiceImpl(frameworkFileService, properties);
    }

    @Test
    void uploadRejectsEmptyFile() {
        MockMultipartFile file = new MockMultipartFile("file", "a.txt", "text/plain",
                new byte[0]);

        assertThatThrownBy(() -> fileService.upload(file, BizSourceEnum.DEFAULT, false,
                "batch", 1L, "a.txt"))
                .isInstanceOf(AbstractException.class)
                .extracting(e -> ((AbstractException) e).getErrorCode())
                .isEqualTo(FileErrorCode.FILE_IS_EMPTY.getCode());
    }

    @Test
    void uploadRejectsBlockedExtension() {
        MockMultipartFile file = new MockMultipartFile("file", "evil.html", "text/html",
                new byte[] {1, 2, 3});

        assertThatThrownBy(() -> fileService.upload(file, BizSourceEnum.DEFAULT, false,
                "batch", 1L, "evil.html"))
                .isInstanceOf(AbstractException.class)
                .extracting(e -> ((AbstractException) e).getErrorCode())
                .isEqualTo(FileErrorCode.FILE_TYPE_NOT_ALLOWED.getCode());
    }

    @Test
    void uploadRejectsUnsupportedPublicReadExtension() {
        MockMultipartFile file = new MockMultipartFile("file", "archive.zip",
                "application/zip", new byte[] {1, 2, 3});

        assertThatThrownBy(() -> fileService.upload(file, BizSourceEnum.DEFAULT, true,
                "batch", 1L, "archive.zip"))
                .isInstanceOf(AbstractException.class)
                .extracting(e -> ((AbstractException) e).getErrorCode())
                .isEqualTo(FileErrorCode.FILE_TYPE_NOT_ALLOWED.getCode());
    }

    @Test
    void generatePreSignedDownloadUrlRejectsExcessiveDuration() {
        assertThatThrownBy(() -> fileService.generatePreSignedDownloadUrl(1L,
                Duration.ofDays(30)))
                .isInstanceOf(AbstractException.class)
                .extracting(e -> ((AbstractException) e).getErrorCode())
                .isEqualTo(FileBizErrorCode.INVALID_SIGNATURE_DURATION.getCode());
    }

    @Test
    void updateFileMetadataRejectsMissingId() {
        assertThatThrownBy(() -> fileService.updateFileMetadata(null))
                .isInstanceOf(AbstractException.class)
                .extracting(e -> ((AbstractException) e).getErrorCode())
                .isEqualTo(FileErrorCode.FILE_ID_INVALID.getCode());
    }
}
