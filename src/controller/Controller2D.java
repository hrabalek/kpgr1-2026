package controller;


import view.Panel;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerDDA;

public class Controller2D {
    private final Panel panel;
    private final LineRasterizer rasterizer;



    public Controller2D(Panel panel) {
        this.panel = panel;
        this.rasterizer = new LineRasterizerDDA(panel.getRaster());
        initListeners();
    }

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                rasterizer.rasterize(400, 300, e.getX(), e.getY());
                panel.repaint();
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();


        panel.repaint();
    }
}
