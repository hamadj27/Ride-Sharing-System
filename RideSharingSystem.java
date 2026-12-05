import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.File;

public class RideSharingSystem implements IRideSharingSystem {
    IBST<Integer, IRider> ridersByID; 
    IBST<String, IBST<Integer, IRider>> ridersByName;
    IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

    IBST<Integer, IDriver> driversByID;
    IBST<String, IDriver> driversByVehiclePlate;
    IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;

    IBST<Integer, IRide> ridesByID;
    IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;
    IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupDate;

    public RideSharingSystem() {
        ridersByID = new BST<>();
        ridersByName = new BST<>();
        ridersByHomeCity = new BST<>();
        driversByID = new BST<>();
        driversByVehiclePlate = new BST<>();
        driversByVehicleType = new BST<>();
        ridesByID = new BST<>();
        ridesByPickupLocation = new BST<>();
        ridesByPickupDate = new BST<>();
    }


    // This method load riders in a balanced tree (THIS IS FOR THE BONUS REQUIREMENT AND NOT USED IN main.java)
    public int BONUSLoadRidersFromCSV(String ridersFilePath) {
        if (ridersFilePath == null) return -1;
        LinkedList<IRider> list = new LinkedList<>();
        int count = 0;

        try (BufferedReader bf = new BufferedReader(new FileReader(ridersFilePath))) {
            String s;
            while ((s = bf.readLine()) != null) {
                try {
                    String[] ss = s.split(",");
                    if (ss.length < 5) continue;

                    int id = Integer.parseInt(ss[0].trim());
                    String name = ss[1].trim();
                    String email = ss[2].trim();
                    String phone = ss[3].trim();
                    String homeCity = ss[4].trim();

                    list.insert(new Rider(id, name, phone, email, homeCity));
                    count++;
                } catch (Exception e) {
                }
            }
        } catch (IOException e) {
            return -1;
        }

        if (count == 0) return 0;

        IRider[] arr = new IRider[count];
        list.findFirst();
        for (int i = 0; i < count; i++) {
            arr[i] = list.retrieve();
            if (!list.last()) list.findNext();
        }

        return insertBalancedRiders(arr, 0, count - 1);
    }

    private int insertBalancedRiders(IRider[] arr, int low, int high) {
        if (low > high) return 0;
        int mid = (low + high) / 2;
        int added = addRider(arr[mid]) ? 1 : 0;
        added += insertBalancedRiders(arr, low, mid - 1);
        added += insertBalancedRiders(arr, mid + 1, high);
        return added;
    }


    // This method load drivers in a balanced tree (THIS IS FOR THE BONUS REQUIREMENT AND NOT USED IN main.java)
    public int BONUSLoadDriversFromCSV(String driversFilePath) {
        if (driversFilePath == null) return -1;
        LinkedList<IDriver> list = new LinkedList<>();
        int count = 0;

        try (BufferedReader bf = new BufferedReader(new FileReader(driversFilePath))) {
            String s;
            while ((s = bf.readLine()) != null) {
                try {
                    String[] ss = s.split(",");
                    if (ss.length < 5) continue;

                    int id = Integer.parseInt(ss[0].trim());
                    String name = ss[1].trim();
                    String phone = ss[2].trim();
                    String vehiclePlate = ss[3].trim();
                    VehicleType vehicleType = VehicleType.valueOf(ss[4].trim().toUpperCase());

                    list.insert(new Driver(id, name, phone, vehiclePlate, vehicleType));
                    count++;
                } catch (Exception e) {
                }
            }
        } catch (IOException e) {
            return -1;
        }

        if (count == 0) return 0;

        IDriver[] arr = new IDriver[count];
        list.findFirst();
        for (int i = 0; i < count; i++) {
            arr[i] = list.retrieve();
            if (!list.last()) list.findNext();
        }

        return insertBalancedDrivers(arr, 0, count - 1);
    }

    private int insertBalancedDrivers(IDriver[] arr, int low, int high) {
        if (low > high) return 0;
        int mid = (low + high) / 2;
        int added = addDriver(arr[mid]) ? 1 : 0;
        added += insertBalancedDrivers(arr, low, mid - 1);
        added += insertBalancedDrivers(arr, mid + 1, high);
        return added;
    }



    
    // skips lines that cannot be parsed or added, and returns
	// the number of records added, or -1 if the file cannot be opened.
    public int loadRidersFromCSV(String ridersFilePath) {
        if (ridersFilePath == null) return -1;
        int added = 0;

        try (BufferedReader bf = new BufferedReader(new FileReader(ridersFilePath))) {
            String s;
            while ((s = bf.readLine()) != null) {
                try {
                    String[] ss = s.split(",");
                    if (ss.length < 5) continue;

                    int id = Integer.parseInt(ss[0].trim());
                    String name = ss[1].trim();
                    String email = ss[2].trim();
                    String phone = ss[3].trim();
                    String homeCity = ss[4].trim();

                    if (addRider(new Rider(id, name, phone, email, homeCity))) added++;
                } catch (Exception e) {
                }
            }
        } catch (IOException e) {
            return -1;
        }

        return added;
    }


    // skips lines that cannot be parsed or added, and returns
	// the number of records added, or -1 if the file cannot be opened.
    public int loadDriversFromCSV(String driversFilePath) {
    if (driversFilePath == null) return -1;
    int added = 0;

    try (BufferedReader bf = new BufferedReader(new FileReader(driversFilePath))) {
        String s;
        while ((s = bf.readLine()) != null) {
            try {
                String[] ss = s.split(",");
                if (ss.length < 5) continue;

                int id = Integer.parseInt(ss[0].trim());
                String name = ss[1].trim();
                String phone = ss[2].trim();
                String vehiclePlate = ss[3].trim();
                VehicleType vehicleType = VehicleType.valueOf(ss[4].trim().toUpperCase());

                if (addDriver(new Driver(id, name, phone, vehiclePlate, vehicleType))) added++;
            } catch (Exception e) {
            }
        }
    } catch (IOException e) {
        return -1;
    }

    return added;
}


    // skips lines that cannot be parsed or added, and returns
	// the number of records added, or -1 if the file cannot be opened.
    // Schedules each line with schedulePrivateRide/scheduleSharedRide, in file order.
    public int loadRidesFromCSV(String ridesFilePath) {
    if (ridesFilePath == null) return -1;
    int added = 0;

    try (BufferedReader bf = new BufferedReader(new FileReader(ridesFilePath))) {
        String s;
        while ((s = bf.readLine()) != null) {
            try {
                String[] ss = s.split(",");
                if (ss.length < 7) continue;

                String type = ss[0].trim();
                String pickup = ss[1].trim();
                String startStr = ss[2].trim();
                String endStr = ss[3].trim();
                String dropoff = ss[4].trim();
                int driverId = Integer.parseInt(ss[5].trim());

                IDateTime start = new DateTime(
                    Integer.parseInt(startStr.substring(6, 10)),
                    Integer.parseInt(startStr.substring(0, 2)),
                    Integer.parseInt(startStr.substring(3, 5)),
                    Integer.parseInt(startStr.substring(11, 13)),
                    Integer.parseInt(startStr.substring(14, 16))
                );
                IDateTime end = new DateTime(
                    Integer.parseInt(endStr.substring(6, 10)),
                    Integer.parseInt(endStr.substring(0, 2)),
                    Integer.parseInt(endStr.substring(3, 5)),
                    Integer.parseInt(endStr.substring(11, 13)),
                    Integer.parseInt(endStr.substring(14, 16))
                );
                ITimeSlot timeSlot = new TimeSlot(start, end);

                if (type.equals("PRIVATE")) {
                    int riderId = Integer.parseInt(ss[6].trim());
                    if (schedulePrivateRide(pickup, dropoff, timeSlot, riderId, driverId) != -1) added++;

                } else if (type.equals("SHARED")) {
                    String[] rdrs = ss[6].trim().split(";");
                    int[] riders = new int[rdrs.length];
                    for (int i = 0; i < rdrs.length; i++) {
                        riders[i] = Integer.parseInt(rdrs[i].trim());
                    }
                    if (scheduleSharedRide(pickup, dropoff, timeSlot, riders, driverId) != -1) added++;
                }
            } catch (Exception e) {
            }
        }
    } catch (IOException e) {
        return -1;
    }

    return added;
}


    // Returns false if a rider with the same ID already exists.
    public boolean addRider(IRider rider) {
        if (rider == null) return false;

        int riderId = rider.getId();
        if (!ridersByID.insert(riderId, rider)) return false;

        String riderName = rider.getName();
        String riderHomeCity = rider.getHomeCity();
        if (!ridersByName.findKey(riderName)) ridersByName.insert(riderName, new BST<>());
        if (!ridersByHomeCity.findKey(riderHomeCity)) ridersByHomeCity.insert(riderHomeCity, new BST<>());

        ridersByName.retrieve().insert(riderId, rider);
        ridersByHomeCity.retrieve().insert(riderId, rider);
        return true;
    }


	// Returns false if a driver with the same ID or vehicle plate already exists.
    public boolean addDriver(IDriver driver) {
        if (driver == null) return false;

        if (!driversByID.insert(driver.getId(), driver)) return false;
        if (!driversByVehiclePlate.insert(driver.getVehiclePlate(), driver)) {
            //cancel everything
            driversByID.removeKey(driver.getId());
            return false;
        }
        if (!driversByVehicleType.findKey(driver.getVehicleType())) driversByVehicleType.insert(driver.getVehicleType(), new BST<>());
        driversByVehicleType.retrieve().insert(driver.getId(), driver);
        return true;
    }


    // Returns null if not found.
    public IRider searchRiderById(int riderId) {
        if (!ridersByID.findKey(riderId)) return null;
        return ridersByID.retrieve();
    }


    // Riders whose full name exactly matches, sorted by ID.
    public LinkedList<IRider> searchRidersByName(String fullName) {
        if (fullName == null || !ridersByName.findKey(fullName)) return new LinkedList<>(); //empty list
        return ridersByName.retrieve().inOrder();
    }


    // Riders from the home city, sorted by ID.
    public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {
        if (homeCity == null || !ridersByHomeCity.findKey(homeCity)) return new LinkedList<>(); //empty list
        return ridersByHomeCity.retrieve().inOrder();
    }


    // All riders, sorted by ID.
    public LinkedList<IRider> getAllRiders() {
        return ridersByID.inOrder();
    }


    // Returns null if not found.
    public IDriver searchDriverById(int driverId) {
        if (!driversByID.findKey(driverId)) return null;
        return driversByID.retrieve();
    }


    // Drivers of the vehicle type, sorted by ID.
    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
        if (vehicleType == null || !driversByVehicleType.findKey(vehicleType)) return new LinkedList<>(); //empty list
        return driversByVehicleType.retrieve().inOrder();
    }


    // All drivers, sorted by ID.
    public LinkedList<IDriver> getAllDrivers() {
        return driversByID.inOrder();
    }


	// Removes the rider: their private rides are deleted, they are removed from
	// their shared rides, and shared rides left with no riders are deleted.
	// Deleted rides are removed from every index and schedule
    public boolean removeRider(int riderId) {
        if (!ridersByID.findKey(riderId)) return false;
        IRider rider = ridersByID.retrieve();

        ridersByID.removeKey(riderId);
        
        ridersByName.findKey(rider.getName());
        ridersByHomeCity.findKey(rider.getHomeCity());

        ridersByName.retrieve().removeKey(riderId);
        if (ridersByName.retrieve().empty()) ridersByName.removeKey(rider.getName());

        ridersByHomeCity.retrieve().removeKey(riderId);
        if (ridersByHomeCity.retrieve().empty()) ridersByHomeCity.removeKey(rider.getHomeCity());

        LinkedList<IRide> rides = rider.getSchedule().inOrder();
        rides.findFirst();
        while(rides.retrieve() != null) {
            IRide ride = rides.retrieve();

            if (ride instanceof ISharedRide) {
                ((ISharedRide)ride).removeParticipantById(riderId);

                if (!((ISharedRide)ride).isEmpty()) {
                    rides.findNext();
                    continue;
                }
            }

            cancelRide(ride.getRideId());

            rides.findNext();
        }

        return true;
    }


	// Removes the driver and deletes all their rides from every index and schedule.
    public boolean removeDriver(int driverId) {
        if (!driversByID.findKey(driverId)) return false;
        IDriver driver = driversByID.retrieve();

        driversByID.removeKey(driverId);

        driversByVehiclePlate.removeKey(driver.getVehiclePlate());

        driversByVehicleType.findKey(driver.getVehicleType());
        driversByVehicleType.retrieve().removeKey(driverId);
        if (driversByVehicleType.retrieve().empty()) driversByVehicleType.removeKey(driver.getVehicleType());

        LinkedList<IRide> rides = driver.getSchedule().inOrder();
        rides.findFirst();
        while(rides.retrieve() != null) {
            cancelRide(rides.retrieve().getRideId());
            rides.findNext(); 
        }
        return true;
    }


	// The rider and driver must exist and the time slot must not conflict with
	// either schedule (checked with getSchedule().findKey). Returns the new ride ID, or -1.
	public int schedulePrivateRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int riderId, int driverId) {
        if (pickupLocation == null || dropoffLocation == null || timeSlot == null) return -1;
        if (!ridersByID.findKey(riderId)) return -1;
        if (!driversByID.findKey(driverId)) return -1;
        IRider rider = ridersByID.retrieve();
        IDriver driver = driversByID.retrieve();

        if (rider.getSchedule().findKey(timeSlot)) return -1;
        if (driver.getSchedule().findKey(timeSlot)) return -1;

        IRide ride = new PrivateRide(Ride.latestRideId++, driver, pickupLocation, dropoffLocation, timeSlot, rider);

        ridesByID.insert(ride.getRideId(), ride);

        if (!ridesByPickupDate.findKey(timeSlot.getStart())) ridesByPickupDate.insert(timeSlot.getStart(), new BST<>());
        ridesByPickupDate.retrieve().insert(ride.getRideId(), ride);

        if (!ridesByPickupLocation.findKey(pickupLocation)) ridesByPickupLocation.insert(pickupLocation, new BST<>());
        ridesByPickupLocation.retrieve().insert(ride.getRideId(), ride);

        rider.getSchedule().insert(timeSlot, ride);
        driver.getSchedule().insert(timeSlot, ride);
        return ride.getRideId();
    }


	// Same rules for every rider; riderIds must hold at least two IDs and no
	// duplicates. If any check fails nothing changes. Returns the new ride ID, or -1.
	public int scheduleSharedRide(String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, int[] riderIds, int driverId) {
        if (pickupLocation == null || dropoffLocation == null || timeSlot == null || riderIds == null) return -1;
        IBST<Integer, IRider> riders = new BST<>();
        for(int i = 0; i < riderIds.length; i++) {
            if (!ridersByID.findKey(riderIds[i])) return -1;

            IRider rider = ridersByID.retrieve();
            if (!riders.insert(rider.getId(), rider)) return -1;
        }
        if (riders.size() < 2) return -1;

        if (!driversByID.findKey(driverId)) return -1;
        IDriver driver = driversByID.retrieve();
        if (driver.getSchedule().findKey(timeSlot)) return -1;

        LinkedList<IRider> ridersList = riders.inOrder();
        ridersList.findFirst();
        while(ridersList.retrieve() != null) {
            if (ridersList.retrieve().getSchedule().findKey(timeSlot)) return -1;
            ridersList.findNext();
        }

        IRide ride = new SharedRide(riders, Ride.latestRideId++, driver, pickupLocation, dropoffLocation, timeSlot);

        ridesByID.insert(ride.getRideId(), ride);

        if (!ridesByPickupDate.findKey(timeSlot.getStart())) ridesByPickupDate.insert(timeSlot.getStart(), new BST<>());
        ridesByPickupDate.retrieve().insert(ride.getRideId(), ride);

        if (!ridesByPickupLocation.findKey(pickupLocation)) ridesByPickupLocation.insert(pickupLocation, new BST<>());
        ridesByPickupLocation.retrieve().insert(ride.getRideId(), ride);

        driver.getSchedule().insert(timeSlot, ride);
        ridersList.findFirst();
        while(ridersList.retrieve() != null) {
            ridersList.retrieve().getSchedule().insert(timeSlot, ride);
            ridersList.findNext();
        }
        return ride.getRideId();

    }


	// Rides from the pickup location, sorted by ride ID.
    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {
        if (pickupLocation == null || !ridesByPickupLocation.findKey(pickupLocation)) return new LinkedList<>(); //empty list
        return ridesByPickupLocation.retrieve().inOrder();
    }


	// Rides of any rider with this full name (found through the riders' schedules),
	// each ride once, sorted by ride ID.
    public LinkedList<IRide> searchRidesByRiderName(String riderName) {
        if (riderName == null || !ridersByName.findKey(riderName)) return new LinkedList<>(); //empty list
        LinkedList<IRider> riders = ridersByName.retrieve().inOrder();
        IBST<Integer, IRide> result = new BST<>();

        riders.findFirst();
        while(riders.retrieve() != null) {
            IRider rider = riders.retrieve();
            LinkedList<IRide> rides = rider.getSchedule().inOrder();
            rides.findFirst();
            while(rides.retrieve() != null) {
                IRide ride = rides.retrieve();
                result.insert(ride.getRideId(), ride);
                rides.findNext();
            }
            riders.findNext();    
        }

        return result.inOrder();
    }

	// Participants of the shared ride with this ID, sorted by rider ID.
    public LinkedList<IRider> getSharedRideParticipants(int rideId) {
        if (!ridesByID.findKey(rideId)) return new LinkedList<>(); //empty list
        IRide ride = ridesByID.retrieve();
        if (!(ride instanceof ISharedRide)) return new LinkedList<>(); // empty list

        return ((ISharedRide)ride).getParticipants();
    }


	// All rides, alphabetically by pickup location (ties by ride ID).
    public LinkedList<IRide> getAllRidesAlphabetically() {
        LinkedList<IBST<Integer, IRide>> list = ridesByPickupLocation.inOrder();
        if (list.empty()) return new LinkedList<>(); // empty list
        list.findFirst();
        LinkedList<IRide> result = list.retrieve().inOrder();
        list.findNext();
        while (list.retrieve() != null) {
            LinkedList<IRide> current = list.retrieve().inOrder();
            current.findFirst();
            while(current.retrieve() != null) {
                result.insertLast(current.retrieve());
                current.findNext();
            }
            list.findNext();
        }

        return result;

    }


	// Deletes the ride from every index and from the schedules of its driver and riders.
	// Returns false if there is no ride with this ID.
    public boolean cancelRide(int rideId) {
        if (!ridesByID.findKey(rideId)) return false;
        IRide ride = ridesByID.retrieve();
        
        ridesByID.removeKey(rideId);
        
        ridesByPickupDate.findKey(ride.getTimeSlot().getStart());
        ridesByPickupDate.retrieve().removeKey(ride.getRideId());
        if (ridesByPickupDate.retrieve().empty()) ridesByPickupDate.removeKey(ride.getTimeSlot().getStart());

        ridesByPickupLocation.findKey(ride.getPickupLocation());
        ridesByPickupLocation.retrieve().removeKey(ride.getRideId());
        if (ridesByPickupLocation.retrieve().empty()) ridesByPickupLocation.removeKey(ride.getPickupLocation());

        ride.getDriver().getSchedule().removeKey(ride.getTimeSlot());

        if (ride instanceof ISharedRide) {
            LinkedList<IRider> riders = ((ISharedRide)ride).getParticipants();
            riders.findFirst();
            while(riders.retrieve() != null) {
                IRider rider = riders.retrieve();
                rider.getSchedule().removeKey(ride.getTimeSlot());
                riders.findNext();
            }
        }  
        else if (ride instanceof IPrivateRide) {
            ((IPrivateRide)ride).getRider().getSchedule().removeKey(ride.getTimeSlot());
        }
        return true;
    }

	// Rides with from <= pickup date/time <= to, sorted by pickup date/time, then ride ID.
    public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
        if (from == null || to == null || from.compareTo(to) > 0) return new LinkedList<>(); //empty list
        LinkedList<IBST<Integer, IRide>> list = ridesByPickupDate.rangeSearch(from, to);
        if (list.empty()) return new LinkedList<>(); //empty list
        list.findFirst();
        LinkedList<IRide> result = list.retrieve().inOrder();
        list.findNext();
        while (list.retrieve() != null) {
            LinkedList<IRide> current = list.retrieve().inOrder();
            current.findFirst();
            while(current.retrieve() != null) {
                result.insertLast(current.retrieve());
                current.findNext();
            }
            list.findNext();
        }

        return result;
    }

	// Drivers of the vehicle type with no ride overlapping the time slot, sorted by ID.
    public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {
        if (timeSlot == null || vehicleType == null || !driversByVehicleType.findKey(vehicleType)) return new LinkedList<>(); //empty list
        LinkedList<IDriver> drivers = driversByVehicleType.retrieve().inOrder();
        drivers.findFirst();
        while (!drivers.last()) {
            if (drivers.retrieve().getSchedule().findKey(timeSlot)) drivers.remove();
            else drivers.findNext();
        }
        if (drivers.retrieve().getSchedule().findKey(timeSlot)) drivers.remove(); // for last element
        return drivers;
    }

	// Number of nodes visited when the rider-ID index is searched for this ID (IBST.nbKeyComp).
    public int nbKeyCompRiderById(int riderId) {
        return ridersByID.nbKeyComp(riderId);
    }

	// size() of the given index; for a BST inside a BST, the number of keys of the outer BST.
    public int indexSize(IndexName index) {
        if (index == null) return 0;
        return switch (index) {
            case RIDERS_BY_ID -> ridersByID.size();
            case RIDERS_BY_NAME -> ridersByName.size();
            case RIDERS_BY_HOME_CITY -> ridersByHomeCity.size();
            case DRIVERS_BY_ID -> driversByID.size();
            case DRIVERS_BY_PLATE -> driversByVehiclePlate.size();
            case DRIVERS_BY_VEHICLE_TYPE -> driversByVehicleType.size();
            case RIDES_BY_ID -> ridesByID.size();
            case RIDES_BY_PICKUP_LOCATION -> ridesByPickupLocation.size();
            case RIDES_BY_PICKUP_TIME -> ridesByPickupDate.size();
        };
    }

	// height() of the given index; for a BST inside a BST, the height of the outer BST.
    public int indexHeight(IndexName index) {
        if (index == null) return 0;
        return switch (index) {
            case RIDERS_BY_ID -> ridersByID.height();
            case RIDERS_BY_NAME -> ridersByName.height();
            case RIDERS_BY_HOME_CITY -> ridersByHomeCity.height();
            case DRIVERS_BY_ID -> driversByID.height();
            case DRIVERS_BY_PLATE -> driversByVehiclePlate.height();
            case DRIVERS_BY_VEHICLE_TYPE -> driversByVehicleType.height();
            case RIDES_BY_ID -> ridesByID.height();
            case RIDES_BY_PICKUP_LOCATION -> ridesByPickupLocation.height();
            case RIDES_BY_PICKUP_TIME -> ridesByPickupDate.height();
        };
    }

}