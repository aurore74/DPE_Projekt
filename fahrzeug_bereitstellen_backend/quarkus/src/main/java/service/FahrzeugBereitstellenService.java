// Autor: Lorenz Schreyer (los5649)

package service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import model.Fahrzeugpapier;
import repository.FahrzeugpapiereRepository;

@ApplicationScoped
public class FahrzeugBereitstellenService {

    @Inject
    FahrzeugpapiereRepository fahrzeugpapiereRepository;

    public void saveFahrzeugpapiere(Fahrzeugpapier fahrzeugpapier) {
        fahrzeugpapiereRepository.persist(fahrzeugpapier);
    }
}
