package edu.thi.demo.service;

import java.util.List;

import edu.thi.demo.model.CarVendor;
import edu.thi.demo.model.Offer;
import edu.thi.demo.repository.CarVendorRepository;
import edu.thi.demo.repository.OfferRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class OfferService{

    @Inject
    OfferRepository offerRepository;
    @Inject
    CarVendorRepository carVendorRepository;

	public List<Offer> getOffers() {
		return offerRepository.getOffers();
	}

    @Transactional
	public void saveOffer(Long vendorId, Integer costs) {
		CarVendor carVendor = carVendorRepository.findById(vendorId);
		Offer offer = new Offer();
		offer.setVendorName(carVendor.getVendorName());
		offer.setCosts(costs);
		
		offerRepository.saveOffer(offer);
	}

   
}