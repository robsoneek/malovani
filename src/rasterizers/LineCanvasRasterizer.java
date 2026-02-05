package rasterizers;

import models.Line;
import models.LineCanvas;

public class LineCanvasRasterizer {
    private Rasterizer lineRasterizer;
    private DottedLineRasterizer dottedLineRasterizer;
    private LockedLineRasterizer lockedLineRasterizer;

    public LineCanvasRasterizer(Rasterizer lineRasterizer, DottedLineRasterizer dottedLineRasterizer, LockedLineRasterizer lockedLineRasterizer){
        this.lineRasterizer = lineRasterizer;
        this.dottedLineRasterizer = dottedLineRasterizer;
        this.lockedLineRasterizer = lockedLineRasterizer;
    }

    public void rasterizeCanvas(LineCanvas lineCanvas){
        for(Line line : lineCanvas.getLines()){
            if(line.isDotted()){
                dottedLineRasterizer.rasterize(line);
            } else if(line.isLocked()){
                lockedLineRasterizer.rasterize(line);
            } else {
                lineRasterizer.rasterize(line);
            }
        }
    }
}