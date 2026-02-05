package rasterizers;

import models.Line;
import models.Point;
import rasters.Raster;
import java.awt.*;

public class DottedLineRasterizer implements Rasterizer {
    private Color defaultColor = Color.RED;
    private Raster raster;
    private final int spacing = 5;

    public DottedLineRasterizer(Color defaultColor, Raster raster) {
        this.defaultColor = defaultColor;
        this.raster = raster;
    }

    @Override
    public void rasterize(Line line) {
        int x1 = line.getP1().getX();
        int y1 = line.getP1().getY();
        int x2 = line.getP2().getX();
        int y2 = line.getP2().getY();

        if (x1 == x2) {
            int start = Math.min(y1, y2);
            int end = Math.max(y1, y2);
            for (int y = start; y <= end; y += spacing) {
                drawPixel(x1, y);
            }
            return;
        }

        double k = (y2 - y1) / (double) (x2 - x1);
        double q = y1 - k * x1;

        if (Math.abs(k) <= 1) {
            int start = Math.min(x1, x2);
            int end = Math.max(x1, x2);
            for (int x = start; x <= end; x += spacing) {
                int y = (int) Math.round(k * x + q);
                drawPixel(x, y);
            }
        } else {
            int start = Math.min(y1, y2);
            int end = Math.max(y1, y2);
            for (int y = start; y <= end; y += spacing) {
                int x = (int) Math.round((y - q) / k);
                drawPixel(x, y);
            }
        }
    }

    private void drawPixel(int x, int y) {
        if (x >= 0 && x < raster.getWidth() && y >= 0 && y < raster.getHeight()) {
            raster.setPixel(x, y, defaultColor.getRGB());
        }
    }

    @Override
    public void setColor(Color color) {
        this.defaultColor = color;
    }

    @Override
    public void setRaster(Raster raster) {
        this.raster = raster;
    }
}