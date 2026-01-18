package edu.thi.demo.service;

// Geschrieben von nit2585 (Niklas Thurner)


import java.util.List;

import edu.thi.demo.model.CarVendor;
import edu.thi.demo.model.CarVendorDto;
import edu.thi.demo.model.Institute;
import edu.thi.demo.model.InstituteDto;
import edu.thi.demo.repository.CarVendorRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class CarVendorService{

    @Inject
    CarVendorRepository carVendorRepository;

    public List<CarVendorDto> checkAvailability(String carType) {
        List<CarVendor> carVendors = carVendorRepository.findByCarType(carType);
        return carVendors == null
                ? List.of()
                : carVendors.stream()
                .map(i -> {
                    CarVendorDto dto = new CarVendorDto();
                    dto.setVendorName(i.getVendorName());
                    dto.setMailAddress(i.getMailAddress());
                    dto.setCarType(i.getCarType());
                    return dto;
                })
                .toList();
    }

    @Transactional
	public void remove(String vendorName) {
		carVendorRepository.remove(vendorName);
		
	}
}