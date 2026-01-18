package edu.thi.demo.repository;

// Geschrieben von nit2585 (Niklas Thurner)


import java.util.List;

import edu.thi.demo.model.CarVendor;
import edu.thi.demo.model.Institute;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CarVendorRepository implements PanacheRepository<CarVendor> {

	public List<CarVendor> findByCarType(String carType) {
		return find("carType", carType).stream().toList();
	}

	public void remove(String vendorName) {
		CarVendor toDelete = find("vendorName", vendorName).firstResult();
		delete(toDelete);
	}
	
}