package com.lcsk42.biz.admin.model.vo;

import com.lcsk42.biz.admin.common.enums.DataScopeEnum;
import com.lcsk42.frameworks.starter.excel.fesod.sheet.annotation.ExcelLine;
import com.lcsk42.frameworks.starter.excel.fesod.sheet.converters.ExcelBaseEnumConverter;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.write.style.ContentRowHeight;
import org.apache.fesod.sheet.annotation.write.style.HeadRowHeight;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@FieldNameConstants
@HeadRowHeight(-1)
@ContentRowHeight(-1)
public class ExcelVO {

    @ExcelLine
    private Long lineNumber;

    @ExcelProperty(value = "字符串列表")
    private List<String> listData;

    @ExcelProperty(value = "枚举", converter = ExcelBaseEnumConverter.class)
    private DataScopeEnum dataScopeEnum;

    @ExcelProperty("localDateTime")
    private LocalDateTime localDateTime;

    @ExcelProperty("localDate")
    private LocalDate localDate;

    @ExcelProperty("localTime")
    private LocalTime localTime;

    @ExcelProperty("长数字")
    private Long longNumber;
}
