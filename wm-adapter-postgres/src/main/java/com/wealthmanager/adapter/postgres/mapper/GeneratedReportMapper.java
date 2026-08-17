package com.wealthmanager.adapter.postgres.mapper;

import com.wealthmanager.adapter.postgres.entity.GeneratedReportEntity;
import com.wealthmanager.domain.GeneratedReport;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GeneratedReportMapper {

    GeneratedReport toDomain(GeneratedReportEntity entity);

    GeneratedReportEntity toEntity(GeneratedReport domain);
}
