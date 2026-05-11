package com.weather.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.weather.dto.WeatherDTOs.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExportService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Gera CSV do histórico de pesquisas */
    public byte[] exportHistoryToCsv(List<HistoryDTO> history) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // BOM para UTF-8 (compatibilidade Excel)
        out.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

        try (CSVPrinter printer = new CSVPrinter(
                new OutputStreamWriter(out, "UTF-8"),
                CSVFormat.DEFAULT.withDelimiter(';').withHeader(
                        "Cidade", "País", "Temperatura (°C)", "Descrição",
                        "Humidade (%)", "Vento (m/s)", "Data/Hora"))) {

            for (HistoryDTO h : history) {
                printer.printRecord(
                        h.getCityName(),
                        h.getCountryCode(),
                        h.getTemperature(),
                        h.getDescription(),
                        h.getHumidity(),
                        h.getWindSpeed(),
                        h.getSearchedAt() != null ? h.getSearchedAt().format(FMT) : ""
                );
            }
        }
        return out.toByteArray();
    }

    /** Gera relatório PDF com dados actuais e histórico */
    public byte[] exportWeatherToPdf(WeatherResponse current,
                                      List<HistoryDTO> history,
                                      String userName) throws DocumentException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 36, 36, 54, 36);
        PdfWriter.getInstance(doc, out);
        doc.open();

        // Fontes
        Font titleFont   = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, new BaseColor(21, 101, 192));
        Font headerFont  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, new BaseColor(25, 118, 210));
        Font normalFont  = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.DARK_GRAY);
        Font tableHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, BaseColor.WHITE);
        Font tableCell   = FontFactory.getFont(FontFactory.HELVETICA, 9, BaseColor.DARK_GRAY);

        // Título
        Paragraph title = new Paragraph("🌤 Relatório Meteorológico", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(6);
        doc.add(title);

        Paragraph meta = new Paragraph("Utilizador: " + userName + "   |   " +
                java.time.LocalDateTime.now().format(FMT), normalFont);
        meta.setAlignment(Element.ALIGN_CENTER);
        meta.setSpacingAfter(20);
        doc.add(meta);

        // Dados actuais
        if (current != null) {
            doc.add(new Paragraph("Condições Actuais — " + current.getCity() + ", " + current.getCountry(), headerFont));
            doc.add(Chunk.NEWLINE);

            PdfPTable info = new PdfPTable(3);
            info.setWidthPercentage(100);
            info.setSpacingAfter(20);
            addInfoCell(info, "Temperatura", current.getTemperature() + "°C", tableCell);
            addInfoCell(info, "Humidade", current.getHumidity() + "%", tableCell);
            addInfoCell(info, "Vento", current.getWindSpeed() + " m/s", tableCell);
            addInfoCell(info, "Pressão", current.getPressure() + " hPa", tableCell);
            addInfoCell(info, "Visibilidade", current.getVisibility() + " km", tableCell);
            addInfoCell(info, "Descrição", current.getDescription(), tableCell);
            doc.add(info);
        }

        // Histórico
        if (!history.isEmpty()) {
            doc.add(new Paragraph("Histórico de Pesquisas", headerFont));
            doc.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(new float[]{2.5f, 1, 1, 2, 1, 1, 2});
            table.setWidthPercentage(100);

            String[] headers = {"Cidade", "País", "Temp(°C)", "Descrição", "Humid.(%)", "Vento(m/s)", "Data"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, tableHeader));
                cell.setBackgroundColor(new BaseColor(21, 101, 192));
                cell.setPadding(6);
                table.addCell(cell);
            }

            boolean alt = false;
            for (HistoryDTO h : history) {
                BaseColor bg = alt ? new BaseColor(232, 244, 253) : BaseColor.WHITE;
                addTableRow(table, tableCell, bg,
                        h.getCityName(), h.getCountryCode(),
                        h.getTemperature() != null ? h.getTemperature().toString() : "-",
                        h.getDescription() != null ? h.getDescription() : "-",
                        h.getHumidity() != null ? h.getHumidity().toString() : "-",
                        h.getWindSpeed() != null ? h.getWindSpeed().toString() : "-",
                        h.getSearchedAt() != null ? h.getSearchedAt().format(FMT) : "-");
                alt = !alt;
            }
            doc.add(table);
        }

        doc.add(Chunk.NEWLINE);
        Paragraph footer = new Paragraph("Sistema de Previsão do Tempo — Relatório gerado automaticamente", normalFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        doc.add(footer);

        doc.close();
        return out.toByteArray();
    }

    private void addInfoCell(PdfPTable table, String label, String value, Font font) {
        PdfPCell cell = new PdfPCell();
        cell.addElement(new Phrase(label + ": ", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9)));
        cell.addElement(new Phrase(value, font));
        cell.setPadding(8);
        cell.setBackgroundColor(new BaseColor(232, 244, 253));
        table.addCell(cell);
    }

    private void addTableRow(PdfPTable table, Font font, BaseColor bg, String... values) {
        for (String v : values) {
            PdfPCell cell = new PdfPCell(new Phrase(v, font));
            cell.setPadding(5);
            cell.setBackgroundColor(bg);
            table.addCell(cell);
        }
    }
}