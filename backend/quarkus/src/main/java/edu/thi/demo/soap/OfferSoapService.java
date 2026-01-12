package edu.thi.demo.soap;

import java.util.List;

import edu.thi.demo.model.Offer;
import edu.thi.demo.service.OfferService;
import jakarta.inject.Inject;
import jakarta.jws.WebMethod;
import jakarta.transaction.Transactional;

public class OfferSoapService {
	
	@Inject
	OfferService offerService;

    @WebMethod
	public List<Offer> getOffers() {
		return offerService.getOffers();
	}

    @WebMethod
    @Transactional
	public void saveOffer(Long vendorId, Integer costs) {
		offerService.saveOffer(vendorId, costs);
	}

}
