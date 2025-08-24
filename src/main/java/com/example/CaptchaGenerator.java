package com.example;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.QuadCurve2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.security.SecureRandom;
import java.util.Base64;

public class CaptchaGenerator {
    private static final SecureRandom random = new SecureRandom();
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private String code;
    private String base64;
    private int len=4;

    public CaptchaGenerator(int width,int height){
        generateCaptcha(width,height);
    }

    public CaptchaGenerator(int width,int height,int len) {
        this.len = len;
        generateCaptcha(width,height);
    }

    public String getCode() {
        return code;
    }

    public String getBase64() {
        return base64;
    }

    private void generateCaptcha(int width ,int height) {
        BufferedImage captchaImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics2D = captchaImage.createGraphics();
        graphics2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics2D.setColor(Color.WHITE);
        graphics2D.fillRect(0, 0, width, height);


        drawRandomDots(graphics2D, width, height);
        drawRandomCircle(graphics2D, width, height);
        drawRandomLine(graphics2D, width, height);

        code = reveiveCode(len);
        drawCode(graphics2D, code, width, height);

        graphics2D.dispose();

        base64=toBase64(captchaImage);
    }

    private void drawRandomDots(Graphics2D graphics2D, int width, int height) {
        int count = random.nextInt(10, 20);
        for (int i = 0; i < count; i++) {
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            graphics2D.setColor(getRandomColor());
            graphics2D.drawOval(x, y, 1, 1);
        }
    }

    private void drawRandomCircle(Graphics2D graphics2D, int width, int height) {
        int count = random.nextInt(10);
        for (int i = 0; i < count; i++) {
            int x = random.nextInt(width);
            int y = random.nextInt(height);
            int w = random.nextInt(width / 2);
            int h = random.nextInt(height / 2);
            int diameter = Math.min(w, h);
            graphics2D.setColor(getRandomColor());
            graphics2D.drawOval(x, y, diameter, diameter);
        }
    }

    private String reveiveCode(int len) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) {
            sb.append(getRandomChar());
        }
        return sb.toString();
    }

    private void drawCode(Graphics2D graphics2D, String code, int width, int height) {
        int charWidth = width / code.length();
        for (int i = 0; i < code.length(); i++) {
            FontMetrics fontMetrics = graphics2D.getFontMetrics();

            graphics2D.setColor(getRandomColor());
            graphics2D.setFont(new Font("Arial", Font.BOLD, Math.min(charWidth, height)));

            String character = String.valueOf(code.charAt(i));
            int x = i * charWidth + (charWidth - fontMetrics.stringWidth(character)) / 2;
            int y = (height + fontMetrics.getAscent()) / 2;

            double angle = Math.toRadians(random.nextInt(60) - 30);
            int angleX = x + fontMetrics.stringWidth(character) / 2;
            int angleY = y - fontMetrics.getDescent() / 2;

            AffineTransform transform = graphics2D.getTransform();
            graphics2D.rotate(angle, angleX, angleY);

            graphics2D.drawString(character, x, y);
            graphics2D.setTransform(transform);
        }
    }

    private void drawRandomLine(Graphics2D graphics2D, int width, int height) {
        int count = random.nextInt(10);
        for (int i = 0; i < count; i++) {

            int x1 = random.nextInt(width);
            int y1 = random.nextInt(height);
            int x2 = random.nextInt(width);
            int y2 = random.nextInt(height);
            graphics2D.setColor(getRandomColor());

            switch (random.nextInt(3)) {
                case 0 -> graphics2D.drawLine(x1, y1, x2, y2);
                case 1 -> {
                    int ctrlX=x1+random.nextInt(width/2)-width/4;
                    int ctrlY=y1+random.nextInt(height/2)-height/4;
                    ctrlX=Math.max(0,Math.min(width,ctrlX));
                    ctrlY=Math.max(0,Math.min(height,ctrlY));
                    graphics2D.draw(new QuadCurve2D.Double(x1, y1, ctrlX, ctrlY, x2, y2));
                }
                case 2 -> {
                    int ctrlX1=x1+random.nextInt(width/2)-width/4;
                    int ctrlY1=y1+random.nextInt(height/2)-height/4;
                    int ctrlX2=x2+random.nextInt(width/2)-width/4;
                    int ctrlY2=y2+random.nextInt(height/2)-height/4;
                    ctrlX1=Math.max(0,Math.min(width,ctrlX1));
                    ctrlY1=Math.max(0,Math.min(height,ctrlY1));
                    ctrlX2=Math.max(0,Math.min(width,ctrlX2));
                    ctrlY2=Math.max(0,Math.min(height,ctrlY2));
                    graphics2D.draw(new CubicCurve2D.Double(x1, y1, ctrlX1, ctrlY1, ctrlX2, ctrlY2,x2,y2));
                }
            }
        }
    }

    private char getRandomChar() {
        return CHARACTERS.charAt(random.nextInt(CHARACTERS.length()));
    }

    private Color getRandomColor() {
        int R = random.nextInt(256);
        int G = random.nextInt(256);
        int B = random.nextInt(256);
        return new Color(R, G, B);
    }

    private String toBase64(BufferedImage image) {
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", os);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(os.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
