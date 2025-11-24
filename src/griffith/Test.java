package griffith;

import java.io.*;
import java.util.*;

public class Test {

	// Buse Nur Shen - 3135928 - 14.03.2024

	// Task One

//	public static void main(String[] args) {
//
//		ArrayList<Circle> circles = new ArrayList<>();
//		Scanner scanner = new Scanner(System.in);
//
//		// Iterates to prompt the user to input color and radius for three different circles.
//		for (int i = 0; i < 3; i++) {
//
//			try {
//		        // Prompts the user to enter color and radius for the current circle.
//				System.out.print("Enter color and radius for circle " + (i + 1) + ": ");
//				String[] input = scanner.nextLine().split(" ");
//
//				double radius = Double.parseDouble(input[1]);	// First input radius
//				String color = input[0];	//// Second input color
//
//		        // Checks if the input format is correct.
//				if (input.length != 2) {
//					throw new IllegalArgumentException("Color and radius must be separated by space.");
//				}
//		        // Checks if the radius is a positive value.
//				if (radius <= 0) {
//					throw new IllegalArgumentException("Radius must be greater than 0.");
//				}
//
//		        // Creates a new Circle object with the given radius and color, then adds it to the ArrayList.
//				Circle circle = new Circle(radius, color);
//				circles.add(circle);
//			}
//
//			catch (Exception e) {
//				System.out.println("Error: " + e.getMessage());
//				System.out.println("Please try again.");
//		        i--; // Allows the loop to repeat the same step in case of an error.
//			}
//
//		}
//		
//		// Sort circles by area size 
//		// (I got help)
//		Collections.sort(circles, Comparator.comparingDouble(circle -> circle.area()));
//		
//		// Prints the circles in order of their areas.
//		System.out.println("In order of area size:");
//		for (int i = 0; i < circles.size(); i++) {
//			Circle circle = circles.get(i);
//
//			System.out.println(circle.getColor() + ": " + circle.area());
//		}
//
//	}

	// Task Two

	public static int MAX_WEIGHT = 100; // Maximum weight allowed in the inventory
	public static ArrayList<Item> inventory = new ArrayList<>(); // ArrayList to hold items in the inventory
	public static Scanner scanner = new Scanner(System.in);
	public static String FILENAME = "inventory.txt"; // Name of the file to save/load inventory data

	public static void main(String[] args) {

		loadInventoryFromFile(); // Load inventory data from file

		// Display menu options
		System.out.println("Choose an option");
		System.out.println("Add: Add a new Item to Inventory");
		System.out.println("Drop: Remove an Item from Inventory");
		System.out.println("Show: See Inventory");
		System.out.println("Quit: Leave menu");

		menuLoop(); // Start the menu loop
	}

	public static void menuLoop() {
		
		// Keeps asking the user for input until they choose to quit.

		String choice = scanner.nextLine().toLowerCase();

		while (!(choice.equals("add") || choice.equals("drop") || choice.equals("show") || choice.equals("quit"))) {
			System.out.println("Invalid choice. Please try again.");
			choice = scanner.nextLine();
		}

		switch (choice) {
		case "add":
			addItem();
			break;
		case "drop":
			removeItem();
			break;
		case "show":
			showInventory();
			break;
		case "quit":
			saveInventoryToFile();
			return;
		}

	}

	public static double calculateWeight() {
		
		// Adds up the weight of all items in the inventory.

		double totalWeight = 0;
		for (int i = 0; i < inventory.size(); i++) {
			Item item = inventory.get(i);
			totalWeight += item.getWeight();
		}
		return totalWeight;

	}

	public static void addItem() {
		
		//Lets the user add a new item, ensuring it doesn't exceed the weight limit.

		System.out.println("Enter Item name and weight");

		String[] input = scanner.nextLine().split(" "); // Spit input to pieces from space

		try {
			if (input.length != 2) {
				throw new IllegalArgumentException("Name and weight must be separated by space.");
			} // Checks if there is two parts

			String name = input[0]; // First input item name
			double weight = Double.parseDouble(input[1]); // Second input item weight

			if (calculateWeight() + weight <= MAX_WEIGHT) {
				Item item = new Item(name, weight);
				inventory.add(item);
				System.out.println(name + " added to inventory. Current Inventory weight: " + calculateWeight() + "/"
						+ MAX_WEIGHT);
				// Checks if the total weight

			} else {
				System.out.println("Inventory capacity reached.");
			}
		
		} catch (NumberFormatException e) {	// Handles the case where a numerical input cannot be properly parsed.
			System.out.println("Error: Invalid input for weight. Please enter a valid number.");
		} catch (IllegalArgumentException e) {	// Handles a specific case where the input is deemed invalid and displays the relevant error message to the user.
			System.out.println(e.getMessage());
		}
		
		menuLoop();
	}

	public static void removeItem() {
		
		// Allows the user to take out an item by name.

		System.out.println("Enter Item name ");
		String itemName = scanner.nextLine();

		boolean removed = false;
		 for (int i = 0; i < inventory.size(); i++) {
	            Item item = inventory.get(i);
	            // Retrieves each item from the inventory.
	            if (item.getName().equals(itemName)) {
	                // Checks if the current item's name matches the specified itemName.
	                inventory.remove(i);
	            	// Removes the item from the inventory.
	                removed = true;
	                break;
	            }
	        }

		if (removed) {
			// Prints the message
			System.out.println(itemName + " removed from Iventory, current inventory weight " + calculateWeight());
		} else {
			System.out.println(itemName + " not in Inventory.");
		}

		menuLoop();
	}

	public static void showInventory() {
		
		// Displays what's in the inventory and its total weight.

		if (inventory.isEmpty()) {
			System.out.println("Inventory is empty.");
		} else {
			System.out.println("  Item  :  Weight  ");
			for (int i = 0; i < inventory.size(); i++) {
				Item item = inventory.get(i);
				System.out.println(item.getName() + " : " + item.getWeight() + "kg");
			}
		}

		System.out.println("Total weight : " + calculateWeight());

		menuLoop();

	}

	public static void loadInventoryFromFile() {
		
		// Reads data from a file to fill the inventory.
		
		try (BufferedReader reader = new BufferedReader(new FileReader(FILENAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(" ");
                if (parts.length == 2) {
                    String name = parts[0];
                    double weight = Double.parseDouble(parts[1]);
                    inventory.add(new Item(name, weight));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error loading inventory from file: " + e.getMessage());
        }
	}

	public static void saveInventoryToFile() {
		
		// Saves the current inventory to a file.
		
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILENAME))) {
            for (int i = 0; i < inventory.size(); i++) {
                Item item = inventory.get(i);
                writer.write(item.getName() + " " + item.getWeight() + System.lineSeparator());
            }
        } catch (IOException e) {
            System.out.println("Error saving inventory to file: " + e.getMessage());
        }
    
	}
	
	
}
