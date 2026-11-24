package it.officina.service;

import it.officina.persistence.entity.Ingresso;
import it.officina.persistence.repository.IngressoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class ExcelExportService {

    private final IngressoRepository ingressoRepository;

    public ExcelExportService(IngressoRepository ingressoRepository) {
        this.ingressoRepository = ingressoRepository;
    }

    public byte[] creaExcelPresenti() throws IOException {
        List<Ingresso> presenti = ingressoRepository.findPresenti();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Veicoli presenti");

        String[] titoli = {"Targa", "Marca", "Modello", "Proprietario", "Telefono",
                "Data ingresso", "Stato", "Inizio lavorazione", "Fine lavorazione", "Data ritiro"};
        Row intestazione = sheet.createRow(0);
        for (int i = 0; i < titoli.length; i++) {
            intestazione.createCell(i).setCellValue(titoli[i]);
            sheet.setColumnWidth(i, 20 * 256);
        }

        // una riga per ogni veicolo presente
        int numeroRiga = 1;
        for (Ingresso ingresso : presenti) {
            Row riga = sheet.createRow(numeroRiga);
            numeroRiga++;

            riga.createCell(0).setCellValue(ingresso.getVeicolo().getTarga());
            riga.createCell(1).setCellValue(ingresso.getVeicolo().getMarca());
            riga.createCell(2).setCellValue(ingresso.getVeicolo().getModello());
            riga.createCell(3).setCellValue(ingresso.getVeicolo().getProprietario().getNome()
                    + " " + ingresso.getVeicolo().getProprietario().getCognome());
            riga.createCell(4).setCellValue(ingresso.getVeicolo().getProprietario().getTelefono());
            riga.createCell(5).setCellValue(testo(ingresso.getDataIngresso()));
            riga.createCell(6).setCellValue(ingresso.getStato());
            riga.createCell(7).setCellValue(testo(ingresso.getDataInizioLavorazione()));
            riga.createCell(8).setCellValue(testo(ingresso.getDataFineLavorazione()));
            riga.createCell(9).setCellValue(testo(ingresso.getDataRitiro()));
        }

        // scrivo il file in memoria e lo restituisco
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();
        return out.toByteArray();
    }

    // le date vuote diventano una cella vuota
    private String testo(LocalDate data) {
        if (data == null) {
            return "";
        }
        return data.toString();
    }
}
