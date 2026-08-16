package com.wealthmanager.adapter.rest.mapper;

import com.wealthmanager.adapter.rest.dto.AssetClassAllocationDto;
import com.wealthmanager.domain.AssetClassAllocation;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AssetClassAllocationDtoMapper {

    AssetClassAllocationDto toDto(AssetClassAllocation assetClassAllocation);
}
