package edu.thi.demo.resource;

import java.util.List;
import edu.thi.demo.model.Contract;
import edu.thi.demo.model.Institute;
import edu.thi.demo.service.ContractService;
import edu.thi.demo.service.InstituteService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/api/institutes")
public class InstituteResource {
	
    @Inject
    InstituteService instituteService;
	
    @Inject
    ContractService contractService;
    
    @POST
    @Path("/saveContract")
    @Produces(MediaType.APPLICATION_JSON)
    public void saveContract(@QueryParam("contract") String contract){
    	Contract newContract = new Contract();
    	contractService.saveContract(newContract);
    }
    
    @GET
    @Path("/createContractDraft")
    @Produces(MediaType.APPLICATION_JSON)
    public Contract createContractDraft() {
    	//TODO create variables for a contract
    	Contract newContract = new Contract();
    	return newContract;
    }
    
    @GET
    @Path("/identify")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Institute> identify(@QueryParam("contractDraft") String contractDraft) {
    	Contract contract = new Contract();
    	//TODO add fields of contractDraft
    	return instituteService.checkSuitableInstitutes(contract);
    }
    
    @PUT
    @Path("/remove")
    @Consumes(MediaType.APPLICATION_JSON)
    public void removeInstitute(@QueryParam("instituteId") Long instituteId) {
    	instituteService.remove(instituteId);
    }
    
    @GET
    @Path("/analyseRefusal")
    @Produces(MediaType.APPLICATION_JSON)
    public boolean analyseRefusal() {
    	boolean negotiable = false;
    	//TODO
		return negotiable;
    }
    
    @GET
    @Path("/contracts")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Contract> getContracts() {
    	return contractService.getAllContracts();
		
    }
    
    

}
