package com.example.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;

import com.example.dto.JobApplicantRequestDTO;
import com.example.dto.JobApplicantResponseDTO;
import com.example.model.JobApplicant;

@Mapper(componentModel = "spring")
public interface JobApplicantEntityToJobApplicantDTOMapper {
	@BeanMapping(ignoreUnmappedSourceProperties = {"password"})
	JobApplicantResponseDTO toDTO(JobApplicant jobApplicant);
	
	@BeanMapping(ignoreUnmappedSourceProperties = {"confirmPassword"})
	JobApplicant toEntity(JobApplicantRequestDTO jobApplicantRequestDTO);
}