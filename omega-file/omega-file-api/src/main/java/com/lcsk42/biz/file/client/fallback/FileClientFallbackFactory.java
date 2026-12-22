package com.lcsk42.biz.file.client.fallback;

import com.lcsk42.biz.file.client.FileClient;
import com.lcsk42.biz.file.common.enums.BizSourceEnum;
import com.lcsk42.biz.file.model.dto.FileMetadataDTO;
import com.lcsk42.biz.file.model.vo.FileVO;
import com.lcsk42.frameworks.starter.convention.errorcode.BaseErrorCode;
import feign.Response;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.web.multipart.MultipartFile;

import java.net.URL;
import java.time.Duration;
import java.util.List;

public class FileClientFallbackFactory implements FallbackFactory<FileClient> {
    @Override
    public FileClient create(Throwable cause) {
        return new FileClient() {
            @Override
            public FileVO upload(MultipartFile file, BizSourceEnum bizSource, Boolean publicRead,
                    String batchId, Long id, String name) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public Response download(Long id) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public URL generatePreSignedDownloadUrl(Long id, Duration signatureDuration) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public FileVO getById(Long id) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public List<FileVO> listByBatchId(String batchId) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public Boolean deleteById(Long id) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public Boolean deleteByBatchId(String batchId) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public URL generatePreSignedUploadUrl(BizSourceEnum bizSource, Boolean publicRead,
                    String batchId, Long id, String name, Duration signatureDuration) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }

            @Override
            public FileVO updateFileMetadata(FileMetadataDTO fileMetadataDTO) {
                throw BaseErrorCode.SERVICE_FEIGN_ERROR.toServiceException();
            }
        };
    }
}
