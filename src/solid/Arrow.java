package solid;

import transforms.Col;
import transforms.Point3D;

import java.awt.*;

public class Arrow extends Solid{
    public Arrow(){
        //naplnit vertex buffer - <-1,1> doporučení

        //v0
        vertexBuffer.add(new Point3D(0,0,0));
        //v1
        vertexBuffer.add(new Point3D(0.8,0,0));
        //v2
        vertexBuffer.add(new Point3D(0.8,-0.25,0));
        //v3
        vertexBuffer.add(new Point3D(1,0,0));
        //v4
        vertexBuffer.add(new Point3D(0.8,0.25,0));
        //naplnit index buffer
        indexBuffer.add(0);
        indexBuffer.add(1);
        indexBuffer.add(4);
        indexBuffer.add(2);
        indexBuffer.add(3);
        indexBuffer.add(2);
        indexBuffer.add(4);
        indexBuffer.add(3);

        color = new Col(0xFFFFFF);

    }
}
