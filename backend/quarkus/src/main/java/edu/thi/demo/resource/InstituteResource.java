package edu.thi.demo.resource;

// Geschrieben von nit2585 (Niklas Thurner)


import com.fasterxml.jackson.databind.JsonNode;
import edu.thi.demo.model.*;
import edu.thi.demo.service.ContractService;
import edu.thi.demo.service.InstituteService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/api/institutes")
public class InstituteResource {

    @Inject
    InstituteService instituteService;

    @Inject
    ContractService contractService;

    @POST
    @Path("/saveContract")
    @Consumes(MediaType.APPLICATION_JSON)
    public void saveContract(JsonNode payload) {
        String borrower = payload.path("borrower").asText("");
        double interestRate = payload.path("interestRate").asDouble(0.0);
        String lender = payload.path("lender").asText("");;
        int loan = payload.path("loan").asInt(0);

        ContractDto contractDto = new ContractDto();
        contractDto.setBorrower(borrower);
        contractDto.setLender(lender);
        contractDto.setInterestRate(interestRate);
        contractDto.setLoan(loan);
        contractService.saveContract(contractDto);
    }

    @GET
    @Path("/createContractDraft")
    @Produces(MediaType.APPLICATION_JSON)
    public ContractDto createContractDraft(@QueryParam("customerName") String customerName,
                                        @QueryParam("totalCosts") Integer totalCosts) {
        ContractDto contractDto = new ContractDto();
        contractDto.setBorrower(customerName);
        contractDto.setLender("");
        contractDto.setInterestRate(0);
        contractDto.setLoan(totalCosts);
        return contractDto;
    }

    @POST
    @Path("/identify")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    public List<InstituteDto> identify(JsonNode payload) {

        String borrower = payload.path("borrower").asText("");
        double interestRate = payload.path("interestRate").asDouble(0.0);
        String lender = payload.path("lender").asText("");;
        int loan = payload.path("loan").asInt(0);

        ContractDto contractDto = new ContractDto();
        contractDto.setBorrower(borrower);
        contractDto.setLender(lender);
        contractDto.setInterestRate(interestRate);
        contractDto.setLoan(loan);

        return instituteService.checkSuitableInstitutes(contractDto);
    }

    @POST
    @Path("/inquiry")
    @Consumes(MediaType.APPLICATION_JSON)
    public void doInquiry(InstituteInquiryDto dto) {

        String mailAddress = dto.mailAddress;
        ContractDto contractDto = dto.contractDto;

        System.out.print("Sent out an E-Mail to the address:" + mailAddress + ".\n The E-Mail references the contract(" + contractDto.toString() + ")"
                + "for a loan inquiry.");
    }

    @PUT
    @Path("/remove")
    @Consumes(MediaType.APPLICATION_JSON)
    public void removeInstitute(@QueryParam("name") String instituteName) {
        instituteService.remove(instituteName);
    }

    @GET
    @Path("/contracts")
    @Produces(MediaType.APPLICATION_JSON)
    public List<ContractDto> getContracts() {
        return contractService.getAllContracts();

    }


}
