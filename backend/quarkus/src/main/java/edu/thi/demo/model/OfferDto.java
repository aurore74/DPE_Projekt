package edu.thi.demo.model;

// Geschrieben von nit2585 (Niklas Thurner)


import lombok.ToString;

@ToString
public class OfferDto {

    private String vendorName;
    private Integer costs;

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public Integer getCosts() {
        return costs;
    }

    public void setCosts(Integer costs) {
        this.costs = costs;
    }
}
