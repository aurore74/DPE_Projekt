package edu.thi.demo.soap;

// Geschrieben von nit2585 (Niklas Thurner)



import edu.thi.demo.model.ContractDto;
import edu.thi.demo.service.ContractService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.jws.WebMethod;
import jakarta.jws.WebService;
import jakarta.transaction.Transactional;

import java.util.List;

@WebService
@ApplicationScoped
public class ContractSoapService {

    @Inject
    ContractService contractService;

    @WebMethod
    @Transactional
    public void saveContract(ContractDto newContract) {
        contractService.saveContract(newContract);
    }

    @WebMethod
    public List<ContractDto> getAllContracts() {
        return contractService.getAllContracts();
    }

}
