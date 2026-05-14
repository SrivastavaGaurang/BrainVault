package com.brainvault.util;

import com.brainvault.model.Student;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class IdCardGenerator {

    private static final int CARD_WIDTH = 400;
    private static final int CARD_HEIGHT = 600;
    private static final Color BG_COLOR = new Color(15, 23, 42); // Very dark slate
    private static final Color CARD_BG = new Color(30, 41, 59); // Slate 800
    private static final Color ACCENT_COLOR = new Color(99, 102, 241); // Indigo
    private static final Color TEXT_PRIMARY = Color.WHITE;
    private static final Color TEXT_SECONDARY = new Color(148, 163, 184); // Slate 400

    public static void generate(Student student, File outputFile) throws IOException {
        BufferedImage image = new BufferedImage(CARD_WIDTH, CARD_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();

        // Enable Anti-Aliasing for smooth graphics
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        // 1. Draw outer background (transparent or very dark)
        g2.setColor(BG_COLOR);
        g2.fillRect(0, 0, CARD_WIDTH, CARD_HEIGHT);

        // 2. Draw card base with rounded corners
        g2.setColor(CARD_BG);
        g2.fill(new RoundRectangle2D.Double(20, 20, CARD_WIDTH - 40, CARD_HEIGHT - 40, 30, 30));

        // 3. Draw Header Accent Line
        g2.setColor(ACCENT_COLOR);
        g2.fill(new RoundRectangle2D.Double(20, 20, CARD_WIDTH - 40, 15, 30, 30));
        g2.fillRect(20, 30, CARD_WIDTH - 40, 5); // flatten bottom of the top curve

        // 4. Logo / Institution Name
        g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
        g2.setColor(TEXT_PRIMARY);
        g2.drawString("BrainVault", 140, 70);

        // Subtitle
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.setColor(TEXT_SECONDARY);
        g2.drawString("STUDENT IDENTITY CARD", 130, 90);

        // 5. Draw Profile Photo Placeholder (Circle)
        int photoSize = 140;
        int photoX = (CARD_WIDTH - photoSize) / 2;
        int photoY = 120;
        
        g2.setColor(new Color(51, 65, 85)); // Slate 700 background for photo
        g2.fillOval(photoX, photoY, photoSize, photoSize);
        
        g2.setColor(ACCENT_COLOR);
        g2.setStroke(new BasicStroke(4));
        g2.drawOval(photoX - 2, photoY - 2, photoSize + 4, photoSize + 4);

        // Dummy generic avatar icon
        g2.setColor(TEXT_SECONDARY);
        g2.fillOval(photoX + 35, photoY + 25, 70, 70); // Head
        g2.fillArc(photoX + 15, photoY + 90, 110, 100, 0, 180); // Shoulders

        // 6. Student Name
        g2.setFont(new Font("Segoe UI", Font.BOLD, 26));
        g2.setColor(TEXT_PRIMARY);
        String name = student.getName();
        int nameWidth = g2.getFontMetrics().stringWidth(name);
        g2.drawString(name, (CARD_WIDTH - nameWidth) / 2, 310);

        // 7. Student Roll Number
        g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g2.setColor(ACCENT_COLOR);
        String roll = student.getRollNumber();
        int rollWidth = g2.getFontMetrics().stringWidth(roll);
        g2.drawString(roll, (CARD_WIDTH - rollWidth) / 2, 340);

        // 8. Separator Line
        g2.setColor(new Color(51, 65, 85));
        g2.drawLine(60, 360, CARD_WIDTH - 60, 360);

        // 9. Details Grid
        int labelX = 60;
        int valueX = 160;
        int startY = 400;
        int gapY = 30;

        drawDetailRow(g2, "Course:", student.getDepartment(), labelX, valueX, startY);
        drawDetailRow(g2, "Batch:", String.valueOf(student.getBatchYear()), labelX, valueX, startY + gapY);
        drawDetailRow(g2, "DOB:", student.getDob() != null ? student.getDob().toString() : "N/A", labelX, valueX, startY + gapY * 2);
        drawDetailRow(g2, "Status:", student.getStatus(), labelX, valueX, startY + gapY * 3);

        // 10. Mock Barcode at bottom
        g2.setColor(TEXT_PRIMARY);
        int bx = 80;
        for (int i = 0; i < 40; i++) {
            int w = (int) (Math.random() * 4) + 1;
            g2.fillRect(bx, 520, w, 30);
            bx += w + (int)(Math.random() * 3);
            if (bx > CARD_WIDTH - 80) break;
        }

        g2.dispose();
        ImageIO.write(image, "png", outputFile);
    }

    private static void drawDetailRow(Graphics2D g2, String label, String value, int labelX, int valueX, int y) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.setColor(TEXT_SECONDARY);
        g2.drawString(label, labelX, y);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        g2.setColor(TEXT_PRIMARY);
        g2.drawString(value != null ? value : "N/A", valueX, y);
    }
}
