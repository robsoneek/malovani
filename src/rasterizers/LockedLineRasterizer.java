package rasterizers;

import models.Line;
import models.Point;
import rasters.Raster;
import java.awt.*;

public class LockedLineRasterizer implements Rasterizer {
    private final TrivialRasterizer trivialRasterizer;

    public LockedLineRasterizer(Color defaultColor, Raster raster) {
        this.trivialRasterizer = new TrivialRasterizer(defaultColor, raster);
    }

    @Override
    public void rasterize(Line line) {
        Point snappedEnd = snapToAngle(line.getP1(), line.getP2());
        line.setP2(snappedEnd);

        trivialRasterizer.rasterize(line);
    }

    private Point snapToAngle(Point start, Point end) {
        int dx = end.getX() - start.getX();
        int dy = end.getY() - start.getY();
        int absDx = Math.abs(dx);
        int absDy = Math.abs(dy);

        if (absDx > 2 * absDy) {
            return new Point(end.getX(), start.getY());
        }

        if (absDy > 2 * absDx) {
            return new Point(start.getX(), end.getY());
        }

        int distance = Math.max(absDx, absDy);
        int newX = start.getX() + (dx > 0 ? distance : -distance);
        int newY = start.getY() + (dy > 0 ? distance : -distance);
        return new Point(newX, newY);
    }

    @Override
    public void setColor(Color color) {
        trivialRasterizer.setColor(color);
    }

    @Override
    public void setRaster(Raster raster) {
        trivialRasterizer.setRaster(raster);
    }
}