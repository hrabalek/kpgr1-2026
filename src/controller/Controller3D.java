package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerDDA;
import renderer.Renderer;
import solid.*;
import transforms.*;
import view.Panel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;


public class Controller3D {
    private final List<Solid> axes = new ArrayList<>();
    private final List<Solid> solids = new ArrayList<>();
    private final List<Solid> curves = new ArrayList<>();
    private final Panel panel;
    private LineRasterizer lineRasterizer;

    private Camera camera;
    private Mat4 proj;
    private Renderer renderer;
    private Mat4 perspProj;
    private Mat4 orthoProj;
    private boolean perspective = true;

    private static final double MOVE_SPEED = 0.1;
    private static final double TURN_SPEED = Math.toRadians(5);
    private static final double MOUSE_SENSITIVITY = 0.005;
    private int lastX, lastY;
    private Solid selected = null;
    private static final double PICK_DISTANCE = 8;   // px
    private static final double MOVE_STEP = 0.1;
    private static final double ROT_STEP = Math.toRadians(10);

    public Controller3D(Panel panel) {
        this.panel = panel;
        this.lineRasterizer = new LineRasterizerDDA(panel.getRaster());
        this.camera = new Camera()
                .withPosition(new Vec3D(0.25,-1.5,1))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-22))
                .withFirstPerson(true);
        double aspect = panel.getRaster().getHeight() / (double) panel.getRaster().getWidth();
        perspProj = new Mat4PerspRH(Math.toRadians(90), aspect, 0.1, 100);
        orthoProj = new Mat4OrthoRH(4, 4 * aspect, 0.1, 100);
        proj = perspProj;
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

        Solid pyramid = new Pyramid();
        pyramid.translate(-1.5, 0, 0);
        solids.add(pyramid);

        Solid cone = new Cone(16);
        cone.translate(0, 1, 0);
        solids.add(cone);

        Solid sphere = new Sphere(8, 16);
        sphere.translate(1.5, 0, 0.5);
        solids.add(sphere);

        Point3D start = new Point3D(-0.5, -0.5, 0);
        Point3D end   = new Point3D( 0.5,  0.5, 0);
        Point3D c1    = new Point3D(-0.5,  0.5, 1.2);
        Point3D c2    = new Point3D( 0.5, -0.5, 1.2);

        curves.add(new CubicCurve(Cubic.BEZIER, start, c1, c2, end, 50, 0xFF8800));

        curves.add(new CubicCurve(Cubic.FERGUSON, start, end,
                new Point3D(0, 3, 3), new Point3D(3, 0, -3), 50, 0x00FFFF));         // azurová

        curves.add(new CubicCurve(Cubic.COONS, start, c1, c2, end, 50, 0xFF00FF));
        curves.add(new Polyline(0x606060, start, c1, c2, end));
        for (Solid curve : curves) {
            curve.setParent(pyramid);
        }

        initListeners();
        drawScene();
    }

    private void updateCamera(Camera newCamera) {
        camera = newCamera;
        renderer.setView(camera.getViewMatrix());
        drawScene();
    }
    private boolean transformSelected(int key) {
        switch (key) {
            case KeyEvent.VK_J -> selected.translate(-MOVE_STEP, 0, 0);
            case KeyEvent.VK_L -> selected.translate(MOVE_STEP, 0, 0);
            case KeyEvent.VK_K -> selected.translate(0, -MOVE_STEP, 0);
            case KeyEvent.VK_I -> selected.translate(0, MOVE_STEP, 0);
            case KeyEvent.VK_U -> selected.translate(0, 0, -MOVE_STEP);
            case KeyEvent.VK_O -> selected.translate(0, 0, MOVE_STEP);
            case KeyEvent.VK_R -> selected.rotate(-ROT_STEP, 0, 0);
            case KeyEvent.VK_T -> selected.rotate(ROT_STEP, 0, 0);
            case KeyEvent.VK_F -> selected.rotate(0, -ROT_STEP, 0);
            case KeyEvent.VK_G -> selected.rotate(0, ROT_STEP, 0);
            case KeyEvent.VK_V -> selected.rotate(0, 0, -ROT_STEP);
            case KeyEvent.VK_B -> selected.rotate(0, 0, ROT_STEP);
            case KeyEvent.VK_N -> selected.scale(0.9);
            case KeyEvent.VK_M -> selected.scale(1.1);
            default -> { return false; }
        }
        return true;
    }

    private void initListeners() {
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastX = e.getX();
                lastY = e.getY();
                Solid nearest = null;
                double nearestDist = PICK_DISTANCE;
                for (Solid s : solids) {
                    double d = renderer.distanceTo(s, e.getX(), e.getY());
                    if (d < nearestDist) {
                        nearestDist = d;
                        nearest = s;
                    }
                }
                selected = nearest;   // klik mimo tělesa výběr zruší
                drawScene();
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
                if (selected != null && transformSelected(e.getKeyCode())) {
                    drawScene();
                    return;
                }
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W -> updateCamera(camera.forward(MOVE_SPEED));
                    case KeyEvent.VK_S -> updateCamera(camera.backward(MOVE_SPEED));
                    case KeyEvent.VK_A -> updateCamera(camera.left(MOVE_SPEED));
                    case KeyEvent.VK_D -> updateCamera(camera.right(MOVE_SPEED));
                    case KeyEvent.VK_Q -> updateCamera(camera.addAzimuth(TURN_SPEED));
                    case KeyEvent.VK_E -> updateCamera(camera.addAzimuth(-TURN_SPEED));
                    case KeyEvent.VK_SHIFT -> updateCamera(camera.up(MOVE_SPEED));
                    case KeyEvent.VK_CONTROL -> updateCamera(camera.down(MOVE_SPEED));
                    case KeyEvent.VK_P -> {
                        perspective = !perspective;
                        proj = perspective ? perspProj : orthoProj;
                        renderer.setProj(proj);
                        drawScene();
                    }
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
            if (solid == selected) {
                renderer.render(solid, 0xFFFF00);
            } else {
                renderer.render(solid);
            }
        }
        for (Solid curve : curves) {
            renderer.render(curve);
        }
        if (selected != null) {
            Point3D c = selected.getCenter();
            double size = 0.3;
            Solid[] gizmo = {
                    new Axis(size, 0, 0, 0xFF0000),
                    new Axis(0, size, 0, 0x00FF00),
                    new Axis(0, 0, size, 0x0000FF)
            };
            for (Solid g : gizmo) {
                g.translate(c.getX(), c.getY(), c.getZ());
                renderer.render(g);
            }
        }
        panel.repaint();
    }
}
