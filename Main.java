
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        IRideSharingSystem system = new RideSharingSystem();

        int ridersLoaded = system.loadRidersFromCSV("riders_100.csv");
        int driversLoaded = system.loadDriversFromCSV("drivers_30.csv");
        int ridesLoaded = system.loadRidesFromCSV("rides_40.csv");

        printLoadResult("Riders", ridersLoaded);
        printLoadResult("Drivers", driversLoaded);
        printLoadResult("Rides", ridesLoaded);

        Scanner input = new Scanner(System.in);
        int choice = -1;

        do {
            System.out.println("\n===== Ride Sharing System =====");
            System.out.println("1. List all riders");
            System.out.println("2. Search for a rider by ID");
            System.out.println("3. Search for riders by home city");
            System.out.println("4. List all rides alphabetically");
            System.out.println("5. Show rider or driver schedule");
            System.out.println("6. Show BST index statistics");
            System.out.println("7. Add a rider");
            System.out.println("8. Search rides by pickup time range");
            System.out.println("9. Find available drivers");
            System.out.println("10. Add a ride");
            System.out.println("11. Cancel a ride");
            System.out.println("12. Remove a rider");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(input.nextLine().trim());

                if (choice == 1) {

                    printList(system.getAllRiders());

                } else if (choice == 2) {

                    int id = readInt(input, "Enter rider ID: ");

                    IRider rider = system.searchRiderById(id);

                    if (rider == null) {
                        System.out.println("Rider not found.");
                    } else {
                        System.out.println(rider);
                    }

                    System.out.println("Number of key comparisons: "
                            + system.nbKeyCompRiderById(id));

                } else if (choice == 3) {

                    System.out.print("Enter home city: ");
                    String city = input.nextLine();

                    printList(system.searchRidersByHomeCity(city));

                } else if (choice == 4) {

                    printList(system.getAllRidesAlphabetically());

                } else if (choice == 5) {

                    System.out.println("1. Rider");
                    System.out.println("2. Driver");

                    int type = readInt(input, "Choose person type: ");
                    int id = readInt(input, "Enter ID: ");

                    IPerson person;

                    if (type == 1) {
                        person = system.searchRiderById(id);
                    } else if (type == 2) {
                        person = system.searchDriverById(id);
                    } else {
                        System.out.println("Invalid person type.");
                        continue;
                    }

                    if (person == null) {
                        System.out.println("Person not found.");
                    } else {
                        printList(person.getSchedule().inOrder());
                    }

                } else if (choice == 6) {

                    System.out.printf("%-30s %8s %8s %12s%n",
                            "Index", "Size", "Height", "Min Height");

                    for (IndexName index : IndexName.values()) {

                        int size = system.indexSize(index);
                        int height = system.indexHeight(index);

                        int minHeight = (int) Math.ceil(
                                Math.log(size + 1.0) / Math.log(2));

                        System.out.printf("%-30s %8d %8d %12d%n",
                                index, size, height, minHeight);
                    }

                } else if (choice == 7) {

                    int id = readInt(input, "Enter rider ID: ");

                    System.out.print("Enter name: ");
                    String name = input.nextLine();

                    System.out.print("Enter phone number: ");
                    String phone = input.nextLine();

                    System.out.print("Enter email: ");
                    String email = input.nextLine();

                    System.out.print("Enter home city: ");
                    String city = input.nextLine();

                    IRider rider = new Rider(id, name, phone, email, city);

                    if (system.addRider(rider)) {
                        System.out.println("Rider added successfully.");
                    } else {
                        System.out.println("Failed to add rider.");
                    }

                } else if (choice == 8) {

                    IDateTime from = readDateTime(input,
                            "Enter start date/time (MM/DD/YYYY HH:MM): ");

                    IDateTime to = readDateTime(input,
                            "Enter end date/time (MM/DD/YYYY HH:MM): ");

                    if (from.compareTo(to) > 0) {
                        System.out.println("Invalid date/time range.");
                    } else {
                        printList(system.searchRidesByPickupTimeRange(from, to));
                    }

                } else if (choice == 9) {

                    System.out.print("Enter vehicle type "
                            + "(SEDAN, LUXURY_SEDAN, SUV, VAN): ");

                    VehicleType type = VehicleType.valueOf(
                            input.nextLine().trim().toUpperCase());

                    ITimeSlot slot = readTimeSlot(input);

                    printList(system.findAvailableDrivers(slot, type));

                } else if (choice == 10) {

                    System.out.println("1. Private ride");
                    System.out.println("2. Shared ride");

                    int type = readInt(input, "Choose ride type: ");

                    if (type != 1 && type != 2) {
                        System.out.println("Invalid ride type.");
                        continue;
                    }

                    System.out.print("Enter pickup location: ");
                    String pickup = input.nextLine();

                    System.out.print("Enter drop-off location: ");
                    String dropoff = input.nextLine();

                    ITimeSlot slot = readTimeSlot(input);

                    int driverId = readInt(input, "Enter driver ID: ");
                    int rideId;

                    if (type == 1) {

                        int riderId = readInt(input, "Enter rider ID: ");

                        rideId = system.schedulePrivateRide(
                                pickup, dropoff, slot, riderId, driverId);

                    } else {

                        int count = readInt(input,
                                "Enter number of riders: ");

                        if (count < 2) {
                            System.out.println(
                                    "A shared ride requires at least two riders.");
                            continue;
                        }

                        int[] riderIds = new int[count];

                        for (int i = 0; i < count; i++) {
                            riderIds[i] = readInt(input,
                                    "Enter rider " + (i + 1) + " ID: ");
                        }

                        rideId = system.scheduleSharedRide(
                                pickup, dropoff, slot, riderIds, driverId);
                    }

                    if (rideId == -1) {
                        System.out.println("Failed to schedule ride.");
                    } else {
                        System.out.println("Ride scheduled successfully.");
                        System.out.println("New ride ID: " + rideId);
                    }

                } else if (choice == 11) {

                    int rideId = readInt(input, "Enter ride ID: ");

                    if (system.cancelRide(rideId)) {
                        System.out.println("Ride cancelled successfully.");
                    } else {
                        System.out.println("Failed to cancel ride.");
                    }

                } else if (choice == 12) {

                    int riderId = readInt(input, "Enter rider ID: ");

                    if (system.removeRider(riderId)) {
                        System.out.println("Rider removed successfully.");
                    } else {
                        System.out.println("Failed to remove rider.");
                    }

                } else if (choice == 0) {

                    System.out.println("Goodbye!");

                } else {

                    System.out.println("Invalid choice.");
                }

            } catch (IllegalArgumentException e) {

                System.out.println("Invalid input: " + e.getMessage());
            }

        } while (choice != 0);

        input.close();
    }

    private static void printLoadResult(String type, int count) {

        if (count == -1) {
            System.out.println("Failed to load " + type);
        } else {
            System.out.println(type + " loaded: " + count);
        }
    }

    private static <T> void printList(LinkedList<T> list) {

        if (list.empty()) {
            System.out.println("No results found.");
            return;
        }

        list.findFirst();

        while (true) {

            System.out.println(list.retrieve());

            if (list.last()) {
                break;
            }

            list.findNext();
        }
    }

    private static int readInt(Scanner input, String message) {

        System.out.print(message);
        return Integer.parseInt(input.nextLine().trim());
    }

    private static IDateTime readDateTime(Scanner input, String message) {

        System.out.print(message);
        String value = input.nextLine().trim();

        if (!value.matches("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}")) {
            throw new IllegalArgumentException(
                    "Use MM/DD/YYYY HH:MM format.");
        }

        String[] parts = value.split(" ");
        String[] date = parts[0].split("/");
        String[] time = parts[1].split(":");

        int month = Integer.parseInt(date[0]);
        int day = Integer.parseInt(date[1]);
        int year = Integer.parseInt(date[2]);

        int hour = Integer.parseInt(time[0]);
        int minute = Integer.parseInt(time[1]);

        return new DateTime(year, month, day, hour, minute);
    }

    private static ITimeSlot readTimeSlot(Scanner input) {

        IDateTime start = readDateTime(input,
                "Enter pickup date/time (MM/DD/YYYY HH:MM): ");

        IDateTime end = readDateTime(input,
                "Enter drop-off date/time (MM/DD/YYYY HH:MM): ");

        return new TimeSlot(start, end);
    }
}
