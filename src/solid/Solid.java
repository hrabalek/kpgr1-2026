package solid;

import transforms.*;

import java.util.ArrayList;
import java.util.List;

public abstract class Solid {
    protected List<Point3D> vertexBuffer = new ArrayList<>();
    protected List<Integer> indexBuffer = new ArrayList<>();
    protected void addEdge(int a, int b) {
        indexBuffer.add(a);
        indexBuffer.add(b);
    }

    protected Col color = new Col(0xffffff);
    protected Vec3D position = new Vec3D(0, 0, 0);
    protected double rotX = 0, rotY = 0, rotZ = 0; // v radiánech
    protected double scale = 1;

    public Mat4 getModel() {
        return new Mat4Scale(scale)
                .mul(new Mat4RotXYZ(rotX, rotY, rotZ))
                .mul(new Mat4Transl(position));
    }

    public void translate(double dx, double dy, double dz) {
        position = position.add(new Vec3D(dx, dy, dz));
    }

    public void rotate(double ax, double ay, double az) {
        rotX += ax;
        rotY += ay;
        rotZ += az;
    }

    public void scale(double factor) {
        scale *= factor;
    }


    public List<Integer> getIndexBuffer() {
        return indexBuffer;
    }

    public List<Point3D> getVertexBuffer() {
        return vertexBuffer;
    }
    public Col getColor() {
        return color;
    }

    public void setColor(Col color) {
        this.color = color;
    }
}


