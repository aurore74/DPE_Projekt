package edu.thi.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class VendorInquiryDto {
    public String eMail;
    public String carType;
}