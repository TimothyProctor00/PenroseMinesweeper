package com.game.penrose.color;
@FunctionalInterface
public interface ChannelFunction {
    public abstract float channelValue(float baseValue, int index, int size);
}
