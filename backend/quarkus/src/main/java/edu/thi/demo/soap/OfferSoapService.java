package edu.thi.demo.soap;

// Geschrieben von nit2585 (Niklas Thurner)


import edu.thi.demo.model.OfferDto;
import edu.thi.demo.service.OfferService;
import jakarta.inject.Inject;
import jakarta.jws.WebMethod;
import jakarta.transaction.Transactional;

import java.util.List;

public class OfferSoapService {

    @Inject
    OfferService offerService;

    @WebMethod
    public List<OfferDto> getOffers() {
        return offerService.getOffers();
    }

    @WebMethod
    @Transactional
    public void saveOffer(String vendorName, Integer costs) {
        offerService.saveOffer(vendorName, costs);
    }

}
