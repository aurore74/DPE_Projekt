package edu.thi.demo.service;

import java.util.List;

import edu.thi.demo.model.Contract;
import edu.thi.demo.repository.ContractRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ContractService {
	
    @Inject
    ContractRepository contractRepository;

	@Transactional
	public void saveContract(Contract newContract) {
		contractRepository.saveContract(newContract);
	}

	public List<Contract> getAllContracts() {
		return contractRepository.getAllContracts();
	}


}
