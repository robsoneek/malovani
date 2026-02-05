import models.Line;
import models.LineCanvas;
import models.Point;
import rasterizers.*;
import rasters.Raster;
import rasters.RasterBufferedImage;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.Serial;


public class App {

    private final JPanel panel;
    private final Raster raster;
    private MouseAdapter mouseAdapter;
    private KeyAdapter keyAdapter;
    private models.Point point;

    private final Rasterizer normalRasterizer;
    private final DottedLineRasterizer dottedRasterizer;
    private final LockedLineRasterizer lockedRasterizer;
    private final LineCanvasRasterizer lineCanvasRasterizer;

    private final LineCanvas lineCanvas;
    private boolean dottedMode = false;
    private boolean lockedMode = false;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App(800, 600).start());
    }

    public void clear(int color) {
        raster.setClearColor(color);
        raster.clear();
    }

    public void present(Graphics graphics) {
        raster.repaint(graphics);
    }

    public void start() {
        clear(0xaaaaaa);
        panel.repaint();
    }

    public App(int width, int height) {
        JFrame frame = new JFrame();

        frame.setLayout(new BorderLayout());

        frame.setTitle("Delta : " + this.getClass().getName());
        frame.setResizable(true);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        raster = new RasterBufferedImage(width, height);

        panel = new JPanel() {
            @Serial
            private static final long serialVersionUID = 1L;

            @Override
            public void paintComponent(Graphics g) {
                super.paintComponent(g);
                present(g);
            }
        };
        panel.setPreferredSize(new Dimension(width, height));

        frame.add(panel, BorderLayout.CENTER);
        frame.pack();
        frame.setVisible(true);

        panel.requestFocus();
        panel.requestFocusInWindow();

        normalRasterizer = new TrivialRasterizer(Color.red, raster);
        dottedRasterizer = new DottedLineRasterizer(Color.red, raster);
        lockedRasterizer = new LockedLineRasterizer(Color.red, raster);
        lineCanvasRasterizer = new LineCanvasRasterizer(normalRasterizer, dottedRasterizer, lockedRasterizer);

        lineCanvas = new LineCanvas();

        createAdapters();
        panel.addMouseMotionListener(mouseAdapter);
        panel.addMouseListener(mouseAdapter);
        panel.addKeyListener(keyAdapter);
    }

    private Rasterizer getCurrentRasterizer() {
        if (lockedMode) return lockedRasterizer;
        if (dottedMode) return dottedRasterizer;
        return normalRasterizer;
    }

    private void redraw() {
        raster.clear();
        lineCanvasRasterizer.rasterizeCanvas(lineCanvas);
        panel.repaint();
    }

    private void createAdapters() {
        mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                point = new Point(e.getX(), e.getY());

                System.out.println(point);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                Point point2 = new Point(e.getX(), e.getY());
                Line line = new Line(point, point2, dottedMode, lockedMode);

                raster.clear();
                lineCanvasRasterizer.rasterizeCanvas(lineCanvas);
                getCurrentRasterizer().rasterize(line);
                panel.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                Point point2 = new Point(e.getX(), e.getY());
                Line line = new Line(point, point2, dottedMode, lockedMode);

                getCurrentRasterizer().rasterize(line);
                lineCanvas.addLine(line);
                redraw();
            }
        };

        keyAdapter = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode() == KeyEvent.VK_CONTROL)
                    dottedMode = true;

                if(e.getKeyCode() == KeyEvent.VK_C){
                    lineCanvas.clear();
                    redraw();
                }

                if(e.getKeyCode() == KeyEvent.VK_SHIFT)
                    lockedMode = true;
            }

            @Override
            public void keyReleased(KeyEvent e) {
                if(e.getKeyCode() == KeyEvent.VK_CONTROL)
                    dottedMode = false;
                if(e.getKeyCode() == KeyEvent.VK_SHIFT)
                    lockedMode = false;
            }
        };
    }

}