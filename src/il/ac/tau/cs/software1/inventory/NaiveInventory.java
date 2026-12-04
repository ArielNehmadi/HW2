package il.ac.tau.cs.software1.inventory;

import java.util.Arrays;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	Collectible[] collectibles ;
	int storedItems ; 

	public NaiveInventory() {
		this.collectibles = new Collectible[INITIAL_CAPACITY];
	}

	@Override
	public void collect(Collectible collectible) {
		if (storedItems == collectibles.length) {
			collectibles = Arrays.copyOf(collectibles, collectibles.length * 2);
		}
		collectibles[storedItems] = collectible;
		storedItems++;
	}

	@Override
	public float getTotalWeight() {
		float totalWeight = 0.0f;
		for (int i = 0; i < storedItems; i++) {
			totalWeight += collectibles[i].getWeight();
		}
		return totalWeight;
	}

	public Collectible[] getCollArr() {
		return collectibles;
	}
	@Override
	public int getCurrentCount() {
		return storedItems;
	}
}
