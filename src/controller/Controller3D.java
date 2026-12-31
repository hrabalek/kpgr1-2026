package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerDDA;
import renderer.Renderer;
import solid.Axis;
import solid.Solid;
import transforms.Camera;
import transforms.Mat4;
import transforms.Mat4PerspRH;
import transforms.Vec3D;
import view.Panel;
import solid.Arrow;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;


public class Controller3D {
    private final List<Solid> axes = new ArrayList<>();
    private final List<Solid> solids = new ArrayList<>();
    private final Panel panel;
    private LineRasterizer lineRasterizer;

    private Camera camera;
    private Mat4 proj;
    private Renderer renderer;

    public Controller3D(Panel panel) {
        this.panel = panel;
        this.lineRasterizer = new LineRasterizerDDA(panel.getRaster());
        this.camera = new Camera()
                .withPosition(new Vec3D(0.25,-1.5,1))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-22))
                .withFirstPerson(true);
        this.proj = new Mat4PerspRH(Math.toRadians(90),panel.getRaster().getHeight() / (double)panel.getRaster().getWidth(),0.1,100);

        renderer = new Renderer(
                panel.getRaster().getWidth(),
                panel.getRaster().getHeight(),
                lineRasterizer,
                camera.getViewMatrix(),
                proj
        );

        axes.add(new Axis(1, 0, 0, 0xFF0000));
        axes.add(new Axis(0, 1, 0, 0x00FF00));
        axes.add(new Axis(0, 0, 1, 0x0000FF));

        solids.add(new Arrow());
        initListeners();
        drawScene();

    }

    private void initListeners() {
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {

            }
        });
    }
    private void drawScene() {
        panel.getRaster().clear();
        for (Solid axis : axes) {
            renderer.render(axis);
        }
        for (Solid solid : solids) {
            renderer.render(solid);
        }
        panel.repaint();
    }
}
