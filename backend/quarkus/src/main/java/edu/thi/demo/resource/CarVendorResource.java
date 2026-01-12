package edu.thi.demo.resource;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import edu.thi.demo.model.CarVendor;
import edu.thi.demo.model.Offer;
import edu.thi.demo.model.RankedOfferDto;
import edu.thi.demo.model.VendorInquiryDto;
import edu.thi.demo.service.CarVendorService;
import edu.thi.demo.service.OfferService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/api/carVendors")
public class CarVendorResource {

    @Inject
    CarVendorService carVendorService;
    
    @Inject
    OfferService offerService;

    @POST
    @Path("/inquiry")
    @Consumes(MediaType.APPLICATION_JSON)
    public void doInquiry(VendorInquiryDto dto) {
    	
        String eMail = dto.eMail;
        String carType = dto.carType;
        
        System.out.print("Sent out an E-Mail to the address:" + eMail + ".\n The E-Mail references the car type (" + carType + ")"
        		+ " the customer is looking to purchase.");
    }
    
    @GET
    @Path("/identify")
    @Produces(MediaType.APPLICATION_JSON)
    public List<CarVendor> identify(@QueryParam("carType") String carType) {
    	return carVendorService.checkAvailability(carType);
		
    }
    
    @PUT
    @Path("/remove")
    @Consumes(MediaType.APPLICATION_JSON)
    public void remove(@QueryParam("vendorId") String vendorId, @QueryParam("carType") String carType) {
		carVendorService.remove(vendorId, carType);
    }
    
    @PUT
    @Path("/saveOffer")
    @Consumes(MediaType.APPLICATION_JSON)
    public void saveOffer(@QueryParam("vendorId") Long vendorId, @QueryParam("costs") Integer costs) {
    	offerService.saveOffer(vendorId, costs);
    }
    
    @GET
    @Path("/offers")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Offer> aggregateOffers() {
    	 return offerService.getOffers();
    }
    
    @GET
    @Path("/evaluateOffers")
    @Produces(MediaType.APPLICATION_JSON)
    public List<RankedOfferDto> evaluateOffers(@QueryParam("offers") String offers) throws JsonMappingException, JsonProcessingException {
    	ObjectMapper mapper = new ObjectMapper();
    	JsonNode root = mapper.readTree(offers);
    	JsonNode offersNode = root.get("evaluateOffersResponse");
    
    	List<Offer> offerList = mapper.convertValue(
    	    offersNode,
    	    new TypeReference<List<Offer>>() {}
    	);
    	
    	offerList.sort(
		    Comparator.comparing(
		        Offer::getCosts,
		        Comparator.nullsLast(Integer::compareTo)
		    )
		);
    	
    	List<RankedOfferDto> ranked = new ArrayList<RankedOfferDto>();

    	int rank = 1;
    	for (Offer o : offerList) {
    	    ranked.add(new RankedOfferDto(rank++, o));
    	}
	    
		return ranked;
    }
}