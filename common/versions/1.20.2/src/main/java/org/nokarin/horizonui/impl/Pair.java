/**
 * Copyright © 2026 nokarin. All Rights Reserved.
 * <p>
 * HorizonUI Source Available License. The terms are in the LICENSE file.
 * You may read this file and submit a contribution to the official repository.
 * You may not redistribute, rebrand, or publish a copy of this code.
 */
package org.nokarin.horizonui.impl;

import java.util.Objects;

public class Pair<U, V> {
	private U first;

	private V second;

	public  Pair(U first, V second) {
		put(first, second);
	}

	public Pair(Pair<U, V> other) {
		this(other.getFirst(), other.getSecond());
	}

	public Pair() { }

	public Pair<U, V> copy() {
		return new Pair<>(this);
	}

	public U getFirst() {
		return first;
	}

	public void setFirst(final U first) {
		this.first = first;
	}

	public Pair<U, V> putFirst(final U first) {
		setFirst(first);
		return this;
	}

	public V getSecond() {
		return second;
	}

	public void setSecond(final V second) {
		this.second = second;
	}

	public void put(final U first, final V second) {
		setFirst(first);
		setSecond(second);
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == this) {
			return true;
		}

		if (!(obj instanceof Pair<?, ?> other)) {
			return false;
		}

		return Objects.equals(other.getFirst(), getFirst()) &&
				Objects.equals(other.getSecond(), getSecond());
	}

	@Override
	public String toString() {
		return "Pair[key=" + (this.getFirst() != null ? this.getFirst().toString() : "N/A") + "; value=" + (this.getSecond() != null ? this.getSecond().toString() : "N/A") + "]";
	}

	@Override
	public int hashCode() {
		return Objects.hash(getFirst(), getSecond());
	}
}
