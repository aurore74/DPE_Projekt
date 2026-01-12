package edu.thi.demo.service;

import java.util.List;

import edu.thi.demo.model.CarVendor;
import edu.thi.demo.repository.CarVendorRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class CarVendorService{

    @Inject
    CarVendorRepository carVendorRepository;

    public List<CarVendor> checkAvailability(String carType) {
        return carVendorRepository.findByCarType(carType);
    }

    @Transactional
	public void remove(String vendorId, String carType) {
		carVendorRepository.remove(vendorId, carType);
		
	}
}