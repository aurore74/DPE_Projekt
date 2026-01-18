package edu.thi.demo.resource;

// Geschrieben von nit2585 (Niklas Thurner)


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.thi.demo.model.*;
import edu.thi.demo.service.CarVendorService;
import edu.thi.demo.service.OfferService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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

        String mailAddress = dto.mailAddress;
        String carType = dto.carType;

        System.out.print("Sent out an E-Mail to the address:" + mailAddress + ".\n The E-Mail references the car type (" + carType + ")"
                + " the customer is looking to purchase.");
    }

    @GET
    @Path("/identify")
    @Produces(MediaType.APPLICATION_JSON)
    public List<CarVendorDto> identify(@QueryParam("carType") String carType) {
        return carVendorService.checkAvailability(carType);
    }

    @PUT
    @Path("/remove")
    @Consumes(MediaType.APPLICATION_JSON)
    public void remove(@QueryParam("vendorName") String vendorName) {
        carVendorService.remove(vendorName);
    }

    @PUT
    @Path("/saveOffer")
    @Consumes(MediaType.APPLICATION_JSON)
    public void saveOffer(@QueryParam("vendorName") String vendorName, @QueryParam("costs") Integer costs) {
        offerService.saveOffer(vendorName, costs);
    }

    @GET
    @Path("/offers")
    @Produces(MediaType.APPLICATION_JSON)
    public List<OfferDto> aggregateOffers() {
        return offerService.getOffers();
    }

    @POST
    @Path("/evaluateOffers")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public List<RankedOfferDto> evaluateOffers(JsonNode jsonNode) throws JsonMappingException, JsonProcessingException {
        List<OfferDto> offerDtos = new ArrayList<OfferDto>();
        for (JsonNode element : jsonNode) {
            OfferDto newOffer = new OfferDto();
            newOffer.setVendorName(element.get("vendorName").asText());
            newOffer.setCosts(element.get("costs").asInt());
            offerDtos.add(newOffer);
        }

        offerDtos.sort(
                Comparator.comparing(
                        OfferDto::getCosts,
                        Comparator.nullsLast(Integer::compareTo)
                )
        );
        List<RankedOfferDto> ranked = new ArrayList<RankedOfferDto>();

        int rank = 1;
        for (OfferDto o : offerDtos) {
            ranked.add(new RankedOfferDto(rank++, o));
        }

        return ranked;
    }
}