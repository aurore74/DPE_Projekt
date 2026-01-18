package edu.thi.demo.service;

// Geschrieben von nit2585 (Niklas Thurner)


import java.util.List;

import edu.thi.demo.model.CarVendor;
import edu.thi.demo.model.CarVendorDto;
import edu.thi.demo.model.Offer;
import edu.thi.demo.model.OfferDto;
import edu.thi.demo.repository.CarVendorRepository;
import edu.thi.demo.repository.OfferRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class OfferService{

    @Inject
    OfferRepository offerRepository;

	public List<OfferDto> getOffers() {
		List<Offer> offers = offerRepository.getOffers();

		return offers == null
				? List.of()
				: offers.stream()
				.map(i -> {
					OfferDto dto = new OfferDto();
					dto.setVendorName(i.getVendorName());
					dto.setCosts(i.getCosts());
					return dto;
				})
				.toList();
	}

    @Transactional
	public void saveOffer(String vendorName, Integer costs) {
		Offer offer = new Offer();
		offer.setVendorName(vendorName);
		offer.setCosts(costs);
		
		offerRepository.saveOffer(offer);
	}

   
}