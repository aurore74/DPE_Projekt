package edu.thi.demo.model;

// Geschrieben von nit2585 (Niklas Thurner)


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.xml.bind.annotation.XmlRootElement;

@Entity
@Table(name = "thi_offers")
@XmlRootElement
public class Offer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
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
