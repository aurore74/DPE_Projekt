package edu.thi.demo.repository;

import java.util.List;

import edu.thi.demo.model.Institute;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class InstituteRepository implements PanacheRepository<Institute> {

	public List<Institute> findAllInstitutes() {
        return findAll().list();
	}

	public void removeInstitute(Long instituteId) {
		deleteById(instituteId);
	}
	
}
