package edu.thi.demo.soap;


import java.util.List;

import edu.thi.demo.model.CarVendor;
import edu.thi.demo.service.CarVendorService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.jws.WebMethod;
import jakarta.jws.WebService;
import jakarta.transaction.Transactional;

@WebService
@ApplicationScoped
public class CarVendorSoapService {
	
	@Inject
	CarVendorService carVendorService;

    @WebMethod
    public List<CarVendor> checkAvailability(String carType) {
        return carVendorService.checkAvailability(carType);
    }

    @WebMethod
    @Transactional
	public void remove(String vendorId, String carType) {
    	carVendorService.remove(vendorId, carType);
	}

}
