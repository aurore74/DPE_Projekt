package edu.thi.demo.model;

public class RankedOfferDto {
	
    private int rank;
    private Offer offer;

    public RankedOfferDto(int rank, Offer offer) {
        this.setRank(rank);
        this.setOffer(offer);
    }

	public int getRank() {
		return rank;
	}

	public void setRank(int rank) {
		this.rank = rank;
	}

	public Offer getOffer() {
		return offer;
	}

	public void setOffer(Offer offer) {
		this.offer = offer;
	}
}