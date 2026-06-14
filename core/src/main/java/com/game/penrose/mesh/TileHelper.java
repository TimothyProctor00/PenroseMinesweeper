package com.game.penrose.mesh;

import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector2;

public abstract class TileHelper {

    public static float[] vectorArrayToFloatArray(Vector2[] vectorArray) {
        float[] floatArray = new float[vectorArray.length * 2];

        for (int i = 0; i < vectorArray.length; i++) {
            floatArray[i * 2] = vectorArray[i].x;
            floatArray[i * 2 + 1] = vectorArray[i].y;
        }
        return floatArray;
    }

    public static Vector2[] floatArrayToVectorArray(float[] floatArray) {
        Vector2[] vectorArray = new Vector2[floatArray.length / 2];

        for (int i = 0; i < vectorArray.length; i++) {
            Vector2 v = new Vector2(floatArray[i * 2], floatArray[i * 2 + 1]);
            vectorArray[i] = v;
            //System.out.println(v);
        }

        return vectorArray;
    }

    public static Vector2 floatArrayToVector(float[] floatArray) {

        return null;
    }

    public static float[] vectorToFloatArray(Vector2 vector) {

        return null;
    }

    public static void displayStringArray(String[] strings) {
        String out = "";
        for (int i = 0; i < strings.length; i++) {
            out = out + "|" + strings[i] + "| ";
        }
        System.out.println(out);
    }

    public static <T> String arrayContents(T[] a){
        String out = "";
        for (int i = 0; i < a.length; i++) {
            out = out + "|" + a[i] + "| ";
        }

        return out;
    }

    public static boolean isClockwise(Polygon polygon) {
        float[] vertices = polygon.getTransformedVertices();
        float signedArea = 0;

        for (int i = 0; i < vertices.length; i += 2) {
            float x1 = vertices[i];
            float y1 = vertices[i + 1];

            // Wrap around to the first vertex
            int nextIndex = (i + 2) % vertices.length;
            float x2 = vertices[nextIndex];
            float y2 = vertices[nextIndex + 1];

            signedArea += (x2 - x1) * (y2 + y1);
        }

        // Positive area means clockwise, negative means counter-clockwise
        return signedArea > 0;
    }

}
