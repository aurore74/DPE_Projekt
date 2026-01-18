package edu.thi.demo.model;

// Geschrieben von nit2585 (Niklas Thurner)


public class RankedOfferDto {
	
    private int rank;
    private OfferDto offerDto;

    public RankedOfferDto(int rank, OfferDto offerDto) {
        this.setRank(rank);
        this.setOffer(offerDto);
    }

	public int getRank() {
		return rank;
	}

	public void setRank(int rank) {
		this.rank = rank;
	}

	public OfferDto getOffer() {
		return offerDto;
	}

	public void setOffer(OfferDto offerDto) {
		this.offerDto = offerDto;
	}
}