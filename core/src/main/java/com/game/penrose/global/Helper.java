package com.game.penrose.global;

import java.math.BigDecimal;
import java.util.NavigableSet;
import java.util.Set;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector2;
import com.game.penrose.color.ColorFunctions;
import com.github.tommyettinger.colorful.hsluv.ColorTools;

import space.earlygrey.shapedrawer.ShapeDrawer;

public abstract class Helper {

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
            // System.out.println(v);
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

    public static <T> String arrayContents(T[] a) {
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

    public static float getAngle(Vector2 point1, Vector2 point2) {
        float angle = (float) Math.toDegrees(Math.atan2(point2.y - point1.y, point2.x - point1.x));
        return normalizeAngle(angle);
    }

    public static float normalizeAngle(float angle) {
        if (angle < 0)
            return angle + 360;
        if (angle >= 360)
            return angle - 360;
        return angle;
    }

    public static <T> T findOrCreateNew(NavigableSet<T> set, T a) {
        var testItem = set.floor(a);
        if (testItem == null) {
            set.add(a);
            return a;
        }
        if (a.equals(testItem)) {
            return testItem;
        }
        set.add(a);
        return a;
    }

    public static <T> T findOrCreateNew(Set<T> set, T a) {
        T result = a;
        for (T o : set) {
            if (o.equals(a)) {
                result = o;
                break;
            }
        }
        return result;
    }

    public static Vector2 vectorFromAngle(float angle){
        return new Vector2((float) Math.cos(Math.toRadians(angle)),(float) Math.sin(Math.toRadians(angle)));
    }
    
    public static Vector2 vectorFromAngleFast(float angle){
        return new Vector2(MathUtils.cosDeg(angle), MathUtils.sinDeg(angle));
    }

    public static Vector2 roundVector(Vector2 vector, float epsilon){
        float precision = 1 / epsilon;
        float x = (float) Math.round(vector.x * precision) / precision;
        float y = (float) Math.round(vector.y * precision) / precision;

        return vector.set(x, y);
    }

    public static BigDecimal bigDst2 (BigDecimal x1, BigDecimal y1, BigDecimal x2, BigDecimal y2) {
		final BigDecimal x_d = x2.subtract(x1);
		final BigDecimal y_d = y2.subtract(y1);
        return  x_d.multiply(x_d).add(y_d.multiply(y_d));
		//return x_d * x_d + y_d * y_d;
	}

    public static BigDecimal bigDot (BigDecimal x1, BigDecimal y1, BigDecimal x2, BigDecimal y2) {
        return x1.multiply(x2).add(y1.multiply(y2));
	}

    public static BigDecimal[] vectorToBigDecimals(Vector2 vector){
        return new BigDecimal[] {new BigDecimal(vector.x), new BigDecimal(vector.y)};
    }

    public static float randomFloatBetween(float min,float max){
        double i = Math.random();
        return (float) i * (max - min) + min;
    }

    public static double randomDoubleBetween(float min,float max){
        double i = Math.random();
        return i * (max - min) + min;
    }

    public static int randomIntBetween(float min,float max){
        return Math.round(randomFloatBetween(min, max));
    }

    public static Color randomColor() {
        float colorFloat = ColorTools.floatGetHSL(
            randomFloatBetween(0, 1),
            randomFloatBetween(.75f, 1),
            randomFloatBetween(.4f, .6f),
            1
        );

        return ColorTools.toColor(new Color(), colorFloat);
    }

    public static Color getComplement(Color color) {
        float floatColor = ColorFunctions.getCompliment(com.github.tommyettinger.colorful.oklab.ColorTools.fromColor(color));
        return com.github.tommyettinger.colorful.oklab.ColorTools.toColor(new Color(), floatColor);
    }

    public static Color dim(Color color, float amount) {
        float floatColor = com.github.tommyettinger.colorful.oklab.ColorTools.fromColor(color);
        floatColor = com.github.tommyettinger.colorful.oklab.ColorTools.darken(floatColor, amount);
        return com.github.tommyettinger.colorful.oklab.ColorTools.toColor(new Color(), floatColor);
    }

    public static Color brighten(Color color, float amount) {
        float floatColor = com.github.tommyettinger.colorful.oklab.ColorTools.fromColor(color);
        floatColor = com.github.tommyettinger.colorful.oklab.ColorTools.lighten(floatColor, amount);
        return com.github.tommyettinger.colorful.oklab.ColorTools.toColor(new Color(), floatColor);
    }

    public static boolean isBright(Color color) {
        float floatColor = com.github.tommyettinger.colorful.oklab.ColorTools.fromColor(color);
        floatColor = com.github.tommyettinger.colorful.oklab.ColorTools.channelL(floatColor);
        return floatColor >= .5;
    }

    public static ShapeDrawer getShapeDrawer(Batch batch) {
        Pixmap pixmap = new Pixmap(1, 1, Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.drawPixel(0, 0);
        var texture = new Texture(pixmap);
        pixmap.dispose();
        TextureRegion region = new TextureRegion(texture, 0, 0, 1, 1);
        //var batch = new PolygonSpriteBatch();
        // texture.dispose();
        
        return new ShapeDrawer(batch, region);
    }

}
