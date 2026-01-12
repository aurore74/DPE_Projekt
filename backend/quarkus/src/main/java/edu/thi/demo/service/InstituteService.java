package edu.thi.demo.service;

import java.util.List;

import edu.thi.demo.model.Contract;
import edu.thi.demo.model.Institute;
import edu.thi.demo.repository.InstituteRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class InstituteService {
	
    @Inject
    InstituteRepository instituteRepository;

	public List<Institute> checkSuitableInstitutes(Contract contract) {
		//TODO adjust request to contract Draft
		return instituteRepository.findAllInstitutes();
	}

	@Transactional
	public void remove(Long instituteId) {
		instituteRepository.removeInstitute(instituteId);
	}
    
    

}
