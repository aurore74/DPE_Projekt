// Autor: Lorenz Schreyer (los5649)

package repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import model.Fahrzeugpapier;

import java.util.List;

@ApplicationScoped
public class FahrzeugpapiereRepository implements PanacheRepository<Fahrzeugpapier> {

}
