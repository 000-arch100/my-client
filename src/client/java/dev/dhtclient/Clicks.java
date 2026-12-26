package dev.dhtclient;

import java.util.ArrayDeque;

/** Counts the clicks made in the last second. */
public class Clicks {
	public static final Clicks LEFT = new Clicks();
	public static final Clicks RIGHT = new Clicks();

	private final ArrayDeque<Long> times = new ArrayDeque<>();

	public void add() {
		times.addLast(System.currentTimeMillis());
	}

	public int perSecond() {
		long oneSecondAgo = System.currentTimeMillis() - 1000;
		while (!times.isEmpty() && times.peekFirst() < oneSecondAgo) {
			times.removeFirst();
		}
		return times.size();
	}
}
