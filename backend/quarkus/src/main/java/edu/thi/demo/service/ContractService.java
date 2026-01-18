package edu.thi.demo.service;

// Geschrieben von nit2585 (Niklas Thurner)


import java.util.List;

import edu.thi.demo.model.Contract;
import edu.thi.demo.model.ContractDto;
import edu.thi.demo.model.Institute;
import edu.thi.demo.model.InstituteDto;
import edu.thi.demo.repository.ContractRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ContractService {
	
    @Inject
    ContractRepository contractRepository;

	@Transactional
	public void saveContract(ContractDto newContract) {
		Contract contract = new Contract();
		contract.setLoan(newContract.getLoan());
		contract.setBorrower(newContract.getBorrower());
		contract.setInterestRate(newContract.getInterestRate());
		contract.setLender(newContract.getLender());
		contractRepository.saveContract(contract);
	}

	public List<ContractDto> getAllContracts() {
		List<Contract> contracts = contractRepository.getAllContracts();
		return contracts == null
				? List.of()
				: contracts.stream()
				.map(i -> {
					ContractDto dto = new ContractDto();
					dto.setBorrower(i.getBorrower());
					dto.setLender(i.getLender());
					dto.setLoan(i.getLoan());
					dto.setInterestRate(i.getInterestRate());
					return dto;
				})
				.toList();
	}


}
