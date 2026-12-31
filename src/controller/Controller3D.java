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

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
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

    private static final double MOVE_SPEED = 0.1;
    private static final double TURN_SPEED = Math.toRadians(5);
    private static final double MOUSE_SENSITIVITY = 0.005;
    private int lastX, lastY;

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
        camera = camera.forward(0.1);

        axes.add(new Axis(1, 0, 0, 0xFF0000));
        axes.add(new Axis(0, 1, 0, 0x00FF00));
        axes.add(new Axis(0, 0, 1, 0x0000FF));

        solids.add(new Arrow());
        initListeners();
        drawScene();

    }

    private void updateCamera(Camera newCamera) {
        camera = newCamera;
        renderer.setView(camera.getViewMatrix());
        drawScene();
    }

    private void initListeners() {
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastX = e.getX();
                lastY = e.getY();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                int dx = e.getX() - lastX;
                int dy = e.getY() - lastY;
                lastX = e.getX();
                lastY = e.getY();

                double zenith = camera.getZenith() - dy * MOUSE_SENSITIVITY;
                zenith = Math.max(-Math.PI / 2, Math.min(Math.PI / 2, zenith));

                updateCamera(camera
                        .addAzimuth(-dx * MOUSE_SENSITIVITY)
                        .withZenith(zenith));
            }
        };
        panel.addMouseListener(mouse);
        panel.addMouseMotionListener(mouse);

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W -> updateCamera(camera.forward(MOVE_SPEED));
                    case KeyEvent.VK_S -> updateCamera(camera.backward(MOVE_SPEED));
                    case KeyEvent.VK_A -> updateCamera(camera.left(MOVE_SPEED));
                    case KeyEvent.VK_D -> updateCamera(camera.right(MOVE_SPEED));
                    case KeyEvent.VK_Q -> updateCamera(camera.addAzimuth(TURN_SPEED));
                    case KeyEvent.VK_E -> updateCamera(camera.addAzimuth(-TURN_SPEED));
                    case KeyEvent.VK_SHIFT -> updateCamera(camera.up(MOVE_SPEED));
                    case KeyEvent.VK_CONTROL -> updateCamera(camera.down(MOVE_SPEED));
                }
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
