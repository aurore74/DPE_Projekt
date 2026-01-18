package edu.thi.demo.service;

// Geschrieben von nit2585 (Niklas Thurner)


import java.util.List;

import edu.thi.demo.model.Contract;
import edu.thi.demo.model.ContractDto;
import edu.thi.demo.model.Institute;
import edu.thi.demo.model.InstituteDto;
import edu.thi.demo.repository.InstituteRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class InstituteService {
	
    @Inject
    InstituteRepository instituteRepository;

	public List<InstituteDto> checkSuitableInstitutes(ContractDto contractDto) {
		List<Institute> institutes = instituteRepository.findAllInstitutes();
		return institutes == null
				? List.of()
				: institutes.stream()
				.map(i -> {
					InstituteDto dto = new InstituteDto();
					dto.setMailAddress(i.getMailAddress());
					dto.setName(i.getName());
					return dto;
				})
				.toList();
	}

	@Transactional
	public void remove(String instituteName) {
		instituteRepository.removeInstitute(instituteName);
	}
    
    

}
