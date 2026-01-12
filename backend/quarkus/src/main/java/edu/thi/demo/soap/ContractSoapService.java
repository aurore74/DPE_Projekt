package edu.thi.demo.soap;


import java.util.List;

import edu.thi.demo.model.Contract;
import edu.thi.demo.service.ContractService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.jws.WebMethod;
import jakarta.jws.WebService;
import jakarta.transaction.Transactional;

@WebService
@ApplicationScoped
public class ContractSoapService {
	
	@Inject
	ContractService contractService;
	
	@WebMethod
	@Transactional
	public void saveContract(Contract newContract) {
		contractService.saveContract(newContract);
	}

	@WebMethod
	public List<Contract> getAllContracts() {
		return contractService.getAllContracts();
	}

}
