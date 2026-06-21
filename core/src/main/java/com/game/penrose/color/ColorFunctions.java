package com.game.penrose.color;

import com.badlogic.gdx.graphics.Color;
import com.github.tommyettinger.colorful.oklab.ColorTools;

public class ColorFunctions {

    public static ColorFunction oklabLinearHue(){
        return new ColorFunction() {

            @Override
            public Color[] defineColors(int size, Color baseColor, float range) {
                float base = ColorTools.fromColor(baseColor);
                float r = Math.clamp(range, 0, 1);

                Color[] colors = new Color[size];
                for (int i = 0; i < size; i++) {
                    float hue = normalize(ColorTools.oklabHue(base) + (i * range/size), 1);
                    float chroma = ColorTools.chroma(base);
                    float lightness = ColorTools.lightness(base);

                    colors[i] = ColorTools.toColor(new Color(), ColorTools.oklabByHCL(hue, chroma, lightness, 1));
                }
                return colors;
            }
            
        };
    }

    private static float normalize(float value, float upperLimit) {
        float result = value;
        
        if(value < 0) {
            result += upperLimit;
        } else if (value > upperLimit) {
            result -= upperLimit;
        }

        return result;
    }
    
}
