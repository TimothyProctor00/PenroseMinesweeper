package com.game.penrose.mesh;

import com.badlogic.gdx.math.Vector2;

public abstract class TileMeshHelper {
    
    
    public static float[] vectorArrayToFloatArray(Vector2[] vectorArray){
        float[] floatArray = new float[vectorArray.length * 2];

        for (int i = 0; i < vectorArray.length; i++) {
            floatArray[i*2] = vectorArray[i].x;
            floatArray[i*2+1] = vectorArray[i].y;
        }
        return floatArray;
    }

    public static Vector2[] floatArrayToVectorArray(float[] floatArray){


        return null;
    }

    public static Vector2 floatArrayToVector(float[] floatArray){


        return null;
    }

    public static float[] vectorToFloatArray(Vector2 vector){


        return null;
    }

    public static void displayStringArray(String[] strings){
        String out = "";
        for (int i = 0; i < strings.length; i++) {
            out = out + "|" + strings[i] + "| ";
        }
        System.out.println(out);
    }
}
