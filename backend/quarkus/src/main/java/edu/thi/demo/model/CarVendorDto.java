package edu.thi.demo.model;

// Geschrieben von nit2585 (Niklas Thurner)


import lombok.ToString;

@ToString
public class CarVendorDto {
    private String vendorName;
    private String mailAddress;
    private String carType;

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public String getMailAddress() {
        return mailAddress;
    }

    public void setMailAddress(String mailAddress) {
        this.mailAddress = mailAddress;
    }

    public String getCarType() {
        return carType;
    }

    public void setCarType(String carType) {
        this.carType = carType;
    }
}
