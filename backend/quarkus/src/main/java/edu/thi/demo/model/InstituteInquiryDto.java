package edu.thi.demo.model;

// Geschrieben von nit2585 (Niklas Thurner)


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InstituteInquiryDto {
    public String mailAddress;
    public ContractDto contractDto;
}