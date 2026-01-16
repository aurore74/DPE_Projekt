package edu.thi.demo.repository;

import java.util.List;

import edu.thi.demo.model.Offer;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class OfferRepository implements PanacheRepository<Offer> {

	public List<Offer> getOffers() {
		return findAll().list();
	}

	public void saveOffer(Offer offer) {
		persist(offer);
	}

	
}
