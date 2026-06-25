package com.game.penrose.color;

import com.badlogic.gdx.graphics.Color;
import com.github.tommyettinger.colorful.oklab.ColorTools;

public class ColorFunctions {

    public static ColorFunction oklabLinearHue(float range){
        return new ColorFunction() {

            @Override
            public Color[] defineColors(int size, Color baseColor) {
                float base = ColorTools.fromColor(baseColor);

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

    public static ColorFunction oklabLCH(ChannelFunction lFunct, ChannelFunction cFunct, ChannelFunction hFunct) {
        return (int size, Color baseColor) -> {
            float base = ColorTools.fromColor(baseColor);
            Color[] colors = new Color[size];

            for (int i = 0; i < size; i++) {
                float hue = hFunct.channelValue(ColorTools.oklabHue(base), i, size);
                float chroma = cFunct.channelValue(ColorTools.chroma(base), i, size);
                float lightness = lFunct.channelValue(ColorTools.lightness(base), i, size);

                colors[i] = ColorTools.toColor(new Color(), ColorTools.oklabByHCL(hue, chroma, lightness, 1));
            }

            return colors;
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

    public static ChannelFunction linear(float range){
        return (float baseValue, int index, int size) -> {
            float increment = range / size;
            float start = normalize(baseValue - range / 2, 1);
            return normalize(start + increment * index, 1);
        };
    }

    public static ChannelFunction constant(){
        return (float baseValue, int index, int size) -> {
            return baseValue;
        };
    }
    
}
