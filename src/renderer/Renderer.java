package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transforms.Mat4;
import transforms.Point3D;
import transforms.Vec3D;

public class Renderer {
    private LineRasterizer lineRasterizer;
    private int width;
    private int height;
    private Mat4 view;
    private Mat4 proj;

    public Renderer(int width, int height, LineRasterizer lineRasterizer, Mat4 view, Mat4 proj) {
        this.width = width;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
        this.view = view;
        this.proj = proj;
    }

    private boolean isInside(Point3D p) {
        double w = p.getW();
        return -w <= p.getX() && p.getX() <= w
                && -w <= p.getY() && p.getY() <= w
                && 0 <= p.getZ() && p.getZ() <= w;
    }

    public void render(Solid solid) {
        render(solid, solid.getColor().getRGB());
    }

    public void render(Solid solid, int color) {
        lineRasterizer.setColor(color);
        Mat4 model = solid.getModel();

        for (int i = 0; i < solid.getIndexBuffer().size() - 1; i += 2) {
            Vec3D a = toScreen(solid.getVertexBuffer().get(solid.getIndexBuffer().get(i)), model);
            Vec3D b = toScreen(solid.getVertexBuffer().get(solid.getIndexBuffer().get(i + 1)), model);

            // Přísné ořezání: hrana, která není celá v zobrazovacím objemu, se zahodí
            if (a == null || b == null) {
                continue;
            }

            lineRasterizer.rasterize(
                    (int) Math.round(a.getX()), (int) Math.round(a.getY()),
                    (int) Math.round(b.getX()), (int) Math.round(b.getY()));
        }
    }

    // Celý řetěz transformací jednoho bodu: model → view → projekce → ořezání → dehomogenizace → okno
    private Vec3D toScreen(Point3D p, Mat4 model) {
        Point3D clip = p.mul(model).mul(view).mul(proj);
        if (!isInside(clip)) {
            return null;
        }
        Vec3D ndc = clip.mul(1 / clip.getW()).ignoreW();
        return transformToWindow(ndc);
    }

    // Nejmenší vzdálenost (v pixelech) bodu (mx, my) od viditelných hran tělesa
    public double distanceTo(Solid solid, int mx, int my) {
        Mat4 model = solid.getModel();
        double best = Double.MAX_VALUE;

        for (int i = 0; i < solid.getIndexBuffer().size() - 1; i += 2) {
            Vec3D a = toScreen(solid.getVertexBuffer().get(solid.getIndexBuffer().get(i)), model);
            Vec3D b = toScreen(solid.getVertexBuffer().get(solid.getIndexBuffer().get(i + 1)), model);
            if (a == null || b == null) {
                continue;
            }
            best = Math.min(best, distancePointSegment(mx, my, a.getX(), a.getY(), b.getX(), b.getY()));
        }
        return best;
    }

    // Vzdálenost bodu P od úsečky AB
    private double distancePointSegment(double px, double py, double ax, double ay, double bx, double by) {
        double dx = bx - ax, dy = by - ay;
        double lenSq = dx * dx + dy * dy;
        double t = (lenSq == 0) ? 0 : ((px - ax) * dx + (py - ay) * dy) / lenSq;
        t = Math.max(0, Math.min(1, t));
        double cx = ax + t * dx, cy = ay + t * dy;
        return Math.hypot(px - cx, py - cy);
    }

    public Vec3D transformToWindow(Vec3D vec) {
        return vec.mul(new Vec3D(1, -1, 1))
                .add(new Vec3D(1, 1, 0))
                .mul(new Vec3D((width - 1) / 2.d, (height - 1) / 2.d, 1));
    }

    public void setLineRasterizer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }
}
