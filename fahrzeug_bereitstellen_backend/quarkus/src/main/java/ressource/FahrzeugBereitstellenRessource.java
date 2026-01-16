// Autor: Lorenz Schreyer (los5649)

package ressource;

import jakarta.annotation.Resource;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;
import model.Fahrzeugpapier;
import service.FahrzeugBereitstellenService;

import java.util.Map;

@Produces("application/json")
@Consumes("application/json")
@Path("/fahrzeug_bereitstellen")
public class FahrzeugBereitstellenRessource {

    @Inject
    FahrzeugBereitstellenService fahrzeugBereitstellenService;

    @POST
    @Consumes("application/json")
    @Path("/ueberweisen")
    public Response ueberweisen(Map<String, Object> map) {
        return Response.ok("Ueberweisung an " + map.get("recipient") + " über " + map.get("price") + " erfolgreich!").build();
    }

    @POST
    @Consumes("application/json")
    @Path("/digitalisieren")
    @Transactional
    public Response digitalisieren(Map<String, Object> map) {
        System.out.println(map);
        if (map.get("fahrzeugpapiere") != null) {
            String fahrzeugpapierstr = map.get("fahrzeugpapiere").toString();
            Fahrzeugpapier fahrzeugpapier = new Fahrzeugpapier(fahrzeugpapierstr);

            fahrzeugBereitstellenService.saveFahrzeugpapiere(fahrzeugpapier);

            return Response.ok(fahrzeugpapier).build();
        } else {
            return Response.status(Response.Status.BAD_REQUEST).entity("Fahrzeugpapiere fehlen!").build();
        }
    }

    @GET
    @Path("/versicherung")
    public Response versicherung() {
        Map<String, Object> versicherungsdaten = Map.of(
                "evb_nummer", "e1234512345"
        );
        return Response.ok(versicherungsdaten).build();
    }
}
