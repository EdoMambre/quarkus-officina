package it.officina.web;

import it.officina.service.ExcelExportService;
import it.officina.service.IngressoService;
import it.officina.service.model.NuovoVeicoloRequest;
import it.officina.service.model.Result;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.io.IOException;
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