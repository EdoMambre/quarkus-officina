package it.officina.web;

import it.officina.service.IngressoService;
import it.officina.service.model.CambioStatoRequest;
import it.officina.service.model.Result;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.Map;

@Path("/ingressi")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class IngressoResource {

    private final IngressoService ingressoService;

    public IngressoResource(IngressoService ingressoService) {
        this.ingressoService = ingressoService;
    }

    @PUT
    @Path("/{id}/stato")
    public Response cambiaStato(@PathParam("id") Long id, CambioStatoRequest richiesta) {
        Result result = ingressoService.cambiaStato(id, richiesta.getStato());

        if (!result.isOk()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("errore", result.getErrorMessage()))
                    .build();
        }
        return Response.ok(Map.of("messaggio", "Stato aggiornato")).build();
    }
}