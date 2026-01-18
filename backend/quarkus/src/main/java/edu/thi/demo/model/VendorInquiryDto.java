package edu.thi.demo.model;

// Geschrieben von nit2585 (Niklas Thurner)


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VendorInquiryDto {
    public String mailAddress;
    public String carType;
}