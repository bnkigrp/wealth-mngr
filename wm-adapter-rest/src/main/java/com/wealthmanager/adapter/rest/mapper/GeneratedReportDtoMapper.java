package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.GeneratedReportDto;
import com.wealthmanager.domain.GeneratedReport;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GeneratedReportDtoMapper {

    GeneratedReportDto toDto(GeneratedReport generatedReport);
}
