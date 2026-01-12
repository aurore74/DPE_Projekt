package edu.thi.demo.soap;


import java.util.List;
import edu.thi.demo.model.Contract;
import edu.thi.demo.model.Institute;
import edu.thi.demo.service.InstituteService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.jws.WebMethod;
import jakarta.jws.WebService;
import jakarta.transaction.Transactional;

@WebService
@ApplicationScoped
public class InstituteSoapService {
	
	@Inject
	InstituteService instituteService;

	@WebMethod
	public List<Institute> checkSuitableInstitutes(Contract contract) {
		//TODO adjust request to contract Draft
		return instituteService.checkSuitableInstitutes(contract);
	}

	@WebMethod
	@Transactional
	public void remove(Long instituteId) {
		instituteService.remove(instituteId);
		
	}
}
