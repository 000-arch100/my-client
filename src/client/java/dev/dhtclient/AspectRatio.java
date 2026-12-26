package dev.dhtclient;

/** The screen shapes you can pick. A ratio of 0 means "leave the game alone". */
public class AspectRatio {
	public static final String[] NAMES = {"Normal", "4:3 stretched", "5:4 stretched", "16:10", "21:9"};
	public static final float[] RATIOS = {0, 4F / 3F, 5F / 4F, 16F / 10F, 21F / 9F};
	public static int selected = 0;
}
