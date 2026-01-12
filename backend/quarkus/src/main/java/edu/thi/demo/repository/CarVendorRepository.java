package edu.thi.demo.repository;

import java.util.List;

import edu.thi.demo.model.CarVendor;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CarVendorRepository implements PanacheRepository<CarVendor> {

	public List<CarVendor> findByCarType(String carType) {
		return list("#CarVendor.findByCarType", carType);
	}

	public void remove(String vendorId, String carType) {
		delete("vendorId = ?1 and carType = ?2", vendorId, carType);
	}
	
}