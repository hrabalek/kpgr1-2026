package solid;

import transforms.Col;
import transforms.Point3D;

public class Axis extends Solid {
    public Axis(double x, double y, double z, int rgb) {
        vertexBuffer.add(new Point3D(0, 0, 0));
        vertexBuffer.add(new Point3D(x, y, z));

        indexBuffer.add(0);
        indexBuffer.add(1);

        color = new Col(rgb);
    }
}