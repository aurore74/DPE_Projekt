package edu.thi.demo.repository;

import java.util.List;

import edu.thi.demo.model.Contract;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ContractRepository implements PanacheRepository<Contract> {

	public void saveContract(Contract newContract) {
		persist(newContract);
	}

	public List<Contract> getAllContracts() {
		return findAll().list();
	}

}
