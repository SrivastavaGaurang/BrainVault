package com.brainvault.service;

import com.brainvault.model.Grade;
import com.brainvault.model.Student;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.io.font.constants.StandardFonts;

import java.util.List;
import java.util.Map;

public class ReportService {

    private static final DeviceRgb HEADER_BG = new DeviceRgb(15, 23, 42);
    private static final DeviceRgb ACCENT = new DeviceRgb(99, 102, 241);

    public void generateStudentReport(Student s, List<Grade> grades,
                                       Map<String, Double> attendance,
                                       double cgpa, String outputPath) throws Exception {
        PdfWriter writer = new PdfWriter(outputPath);
        PdfDocument pdf = new PdfDocument(writer);
        Document doc = new Document(pdf);

        PdfFont bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        PdfFont regular = PdfFontFactory.createFont(StandardFonts.HELVETICA);

        // Title
        doc.add(new Paragraph("BrainVault — Academic Report")
                .setFont(bold).setFontSize(22)
                .setFontColor(new DeviceRgb(15, 23, 42))
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(5));

        doc.add(new Paragraph("Student Record Management System")
                .setFont(regular).setFontSize(10)
                .setFontColor(ColorConstants.GRAY)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20));

        // Student Info
        doc.add(new Paragraph("Student Information")
                .setFont(bold).setFontSize(14)
                .setFontColor(new DeviceRgb(99, 102, 241))
                .setMarginBottom(8));

        Table infoTable = new Table(UnitValue.createPercentArray(new float[]{1, 2, 1, 2}))
                .useAllAvailableWidth();
        addInfoRow(infoTable, "Name:", s.getName(), "Roll No:", s.getRollNumber(), bold, regular);
        addInfoRow(infoTable, "Department:", s.getDepartment(), "Batch:", String.valueOf(s.getBatchYear()), bold, regular);
        addInfoRow(infoTable, "Email:", s.getEmail() != null ? s.getEmail() : "N/A",
                   "CGPA:", String.format("%.2f", cgpa), bold, regular);
        doc.add(infoTable);
        doc.add(new Paragraph("\n"));

        // Grades Table
        if (!grades.isEmpty()) {
            doc.add(new Paragraph("Academic Records")
                    .setFont(bold).setFontSize(14)
                    .setFontColor(ACCENT).setMarginBottom(8));

            Table gradeTable = new Table(UnitValue.createPercentArray(new float[]{1, 3, 2, 2, 2, 1}))
                    .useAllAvailableWidth();

            String[] headers = {"Sem", "Subject", "Marks", "Max", "Percentage", "Grade"};
            for (String h : headers) {
                gradeTable.addHeaderCell(new Cell().add(new Paragraph(h).setFont(bold).setFontSize(9)
                        .setFontColor(ColorConstants.WHITE))
                        .setBackgroundColor(HEADER_BG).setPadding(6));
            }

            for (Grade g : grades) {
                gradeTable.addCell(cellOf(String.valueOf(g.getSemester()), regular));
                gradeTable.addCell(cellOf(g.getSubjectName(), regular));
                gradeTable.addCell(cellOf(String.format("%.1f", g.getMarks()), regular));
                gradeTable.addCell(cellOf(String.format("%.1f", g.getMaxMarks()), regular));
                gradeTable.addCell(cellOf(String.format("%.1f%%", g.getPercentage()), regular));
                gradeTable.addCell(cellOf(g.getGradeLetter(), regular));
            }
            doc.add(gradeTable);
            doc.add(new Paragraph("\n"));
        }

        // Attendance Summary
        if (!attendance.isEmpty()) {
            doc.add(new Paragraph("Attendance Summary")
                    .setFont(bold).setFontSize(14)
                    .setFontColor(ACCENT).setMarginBottom(8));

            Table attTable = new Table(UnitValue.createPercentArray(new float[]{3, 2, 2}))
                    .useAllAvailableWidth();
            attTable.addHeaderCell(new Cell().add(new Paragraph("Subject").setFont(bold).setFontSize(9)
                    .setFontColor(ColorConstants.WHITE)).setBackgroundColor(HEADER_BG).setPadding(6));
            attTable.addHeaderCell(new Cell().add(new Paragraph("Attendance %").setFont(bold).setFontSize(9)
                    .setFontColor(ColorConstants.WHITE)).setBackgroundColor(HEADER_BG).setPadding(6));
            attTable.addHeaderCell(new Cell().add(new Paragraph("Status").setFont(bold).setFontSize(9)
                    .setFontColor(ColorConstants.WHITE)).setBackgroundColor(HEADER_BG).setPadding(6));

            for (Map.Entry<String, Double> entry : attendance.entrySet()) {
                attTable.addCell(cellOf(entry.getKey(), regular));
                attTable.addCell(cellOf(String.format("%.1f%%", entry.getValue()), regular));
                String status = entry.getValue() >= 75 ? "OK" : "LOW";
                attTable.addCell(cellOf(status, regular));
            }
            doc.add(attTable);
        }

        // Footer
        doc.add(new Paragraph("\nGenerated by BrainVault | " + java.time.LocalDate.now())
                .setFont(regular).setFontSize(8)
                .setFontColor(ColorConstants.GRAY)
                .setTextAlignment(TextAlignment.CENTER));

        doc.close();
    }

    private void addInfoRow(Table t, String l1, String v1, String l2, String v2, PdfFont bold, PdfFont regular) {
        t.addCell(new Cell().add(new Paragraph(l1).setFont(bold).setFontSize(10)).setBorder(null).setPadding(4));
        t.addCell(new Cell().add(new Paragraph(v1).setFont(regular).setFontSize(10)).setBorder(null).setPadding(4));
        t.addCell(new Cell().add(new Paragraph(l2).setFont(bold).setFontSize(10)).setBorder(null).setPadding(4));
        t.addCell(new Cell().add(new Paragraph(v2).setFont(regular).setFontSize(10)).setBorder(null).setPadding(4));
    }

    private Cell cellOf(String text, PdfFont font) {
        return new Cell().add(new Paragraph(text).setFont(font).setFontSize(9)).setPadding(5);
    }
}
