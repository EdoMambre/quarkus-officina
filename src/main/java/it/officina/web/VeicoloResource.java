package it.officina.web;

import it.officina.persistence.entity.Ingresso;
import it.officina.service.ExcelExportService;
import it.officina.service.IngressoService;
import it.officina.service.model.NuovoVeicoloRequest;
import it.officina.service.model.Result;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

@Path("/veicoli")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VeicoloResource {

    private final IngressoService ingressoService;
    private final ExcelExportService excelExportService;

    public VeicoloResource(IngressoService ingressoService, ExcelExportService excelExportService) {
        this.ingressoService = ingressoService;
        this.excelExportService = excelExportService;
    }

    // registra un nuovo veicolo con stato = ARRIVATO
    @POST
    public Response nuovoVeicolo(NuovoVeicoloRequest richiesta) {
        Result result = ingressoService.registraArrivo(richiesta);

        if (!result.isOk()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("errore", result.getErrorMessage()))
                    .build();
        }
        return Response.status(Response.Status.CREATED)
                .entity(Map.of("messaggio", "Veicolo registrato"))
                .build();
    }

    // veicoli in officina oggi
    // veicoli in officina il giorno indicato
    @GET
    @Path("/presenti")
    public Response presenti(@QueryParam("data") String data) {
        if (data == null || data.isBlank()) {
            return Response.ok(ingressoService.presentiOggi()).build();
        }
        try {
            LocalDate giorno = LocalDate.parse(data);
            return Response.ok(ingressoService.presentiAlGiorno(giorno)).build();
        } catch (DateTimeParseException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("errore", "Data non valida, usa il formato AAAA-MM-GG"))
                    .build();
        }
    }

    // tutti gli ingressi del veicolo
    @GET
    @Path("/{targa}/storico")
    public List<Ingresso> storico(@PathParam("targa") String targa) {
        return ingressoService.storico(targa);
    }

    // scarica l'elenco Excel dei veicoli presenti oggi
    @GET
    @Path("/presenti/excel")
    @Produces("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public Response esportaExcel() throws IOException {
        byte[] file = excelExportService.creaExcelPresenti();
        return Response.ok(file)
                .header("Content-Disposition", "attachment; filename=\"veicoli_presenti.xlsx\"")
                .build();
    }
}