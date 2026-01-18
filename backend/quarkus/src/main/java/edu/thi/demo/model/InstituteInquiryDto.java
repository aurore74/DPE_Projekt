package edu.thi.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InstituteInquiryDto {
    public String mailAddress;
    public ContractDto contractDto;
}