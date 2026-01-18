package edu.thi.demo.soap;

// Geschrieben von nit2585 (Niklas Thurner)



import java.util.List;
import edu.thi.demo.model.Contract;
import edu.thi.demo.model.ContractDto;
import edu.thi.demo.model.Institute;
import edu.thi.demo.model.InstituteDto;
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
	public List<InstituteDto> checkSuitableInstitutes(ContractDto contractDto) {
		return instituteService.checkSuitableInstitutes(contractDto);
	}

	@WebMethod
	@Transactional
	public void remove(String instituteName) {
		instituteService.remove(instituteName);
	}
}
