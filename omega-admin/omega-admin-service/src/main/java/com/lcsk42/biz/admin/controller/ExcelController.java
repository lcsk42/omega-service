package com.lcsk42.biz.admin.controller;

import com.lcsk42.biz.admin.common.enums.DataScopeEnum;
import com.lcsk42.biz.admin.model.vo.ExcelVO;
import com.lcsk42.frameworks.starter.excel.fesod.sheet.annotation.ExcelResponse;
import com.lcsk42.frameworks.starter.excel.fesod.sheet.annotation.RequestExcelData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Encoding;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/excel")
@RequiredArgsConstructor
@Tag(description = "Excel", name = "Excel")
public class ExcelController {

    @ExcelResponse(name = "导出文件_{timestamp}")
    @GetMapping("/export")
    @Operation(summary = "导出数据为 Excel", description = "导出数据为 Excel")
    public List<ExcelVO> exportData() {
        ExcelVO excelVO = ExcelVO.builder()
                .listData(List.of("str1", "str2", "str3"))
                .dataScopeEnum(DataScopeEnum.ALL)
                .localDateTime(LocalDateTime.now())
                .localDate(LocalDate.now())
                .localTime(LocalTime.now())
                .longNumber(99999999999999999L)
                .build();
        return Collections.singletonList(excelVO);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "导入 Excel",
            description = "导入 Excel 数据",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                            schema = @Schema(type = "object"),
                            encoding = {
                                    @Encoding(
                                            name = "file",
                                            contentType = "application/octet-stream")
                            })))
    public List<ExcelVO> importData(@RequestExcelData List<ExcelVO> data) {
        return data;
    }
}
