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

    public static float normalize(float value, float upperLimit) {
        float result = value;
        
        if(value < 0) {
            result += upperLimit;
        } else if (value > upperLimit) {
            result -= upperLimit;
        }

        return result;
    }

    public static float getChannelCompliment(float channelValue) {
        return normalize(channelValue + .5f, 1);
    }

    public static float getComplimendt(float color) {
        float hue = ColorTools.oklabHue(color);
        float sat = ColorTools.oklabSaturation(color);
        float lightness = ColorTools.oklabLightness(color);
        
        hue = normalize(hue + .5f, 1);

        return ColorTools.oklabByHSL(hue, sat, lightness, 1);
    }

    private static interface Changer {
        public abstract float change(float color);
    }

    private static Changer getCompliment() {
        return (float value) -> {
            return normalize(value + .5f, 1);
        };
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

    public static ChannelFunction linearWithCompliment(float range) {
        // return (float baseValue, int index, int size) -> {
        //     return baseValue;
        // };

        return split(linear(range), linear(range), .5f, getCompliment());
    }

    private static ChannelFunction split(ChannelFunction first, ChannelFunction second, float splitFraction, Changer changer) {
        return (float baseValue, int index, int size) -> {
            int splitPoint = (int) Math.ceil(size * splitFraction);
            if (index <= splitPoint) {
                return first.channelValue(baseValue, index, splitPoint);
            } else {
                if (changer == null) return second.channelValue(baseValue, index % splitPoint, size - splitPoint);
                return second.channelValue(changer.change(baseValue), index % splitPoint, size - splitPoint);
            }

        };
    }


    
}
