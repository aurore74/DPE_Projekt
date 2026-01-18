package edu.thi.demo.soap;

// Geschrieben von nit2585 (Niklas Thurner)



import java.util.List;

import edu.thi.demo.model.CarVendor;
import edu.thi.demo.model.CarVendorDto;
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
    public List<CarVendorDto> checkAvailability(String carType) {
        return carVendorService.checkAvailability(carType);
    }

    @WebMethod
    @Transactional
	public void remove(String vendorName) {
    	carVendorService.remove(vendorName);
	}

}
