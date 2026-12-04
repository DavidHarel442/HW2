package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	private Collectible[] arr;
	private int countStored;

	public NaiveInventory() {
		arr = new Collectible[INITIAL_CAPACITY];
		countStored = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		if (countStored >= INITIAL_CAPACITY) {
			Collectible[] newArr = new Collectible[2 * this.arr.length];
			for (int i = 0; i < this.arr.length; i++) {
				newArr[i] = this.arr[i];
			}
			this.arr = newArr;
		}
		this.arr[countStored] = collectible;
		countStored++;
	}

	@Override
	public float getTotalWeight() {
		float sum = 0;
		for (int i = 0; i < countStored; i++) {
			float currWeight = arr[i].getWeight();
			sum += currWeight;
		}
		return sum;
	}

	@Override
	public int getCurrentCount() {
		return this.countStored;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return this.arr;
	}
}
