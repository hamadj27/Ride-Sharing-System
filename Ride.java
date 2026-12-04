
public abstract class Ride implements IRide {

    static int latestRideId = 1000;

    private final int rideId;
    private final IDriver driver;
    private final String pickupLocation;
    private final String dropoffLocation;
    private final ITimeSlot timeSlot;

    public Ride(int rideId, IDriver driver, String pickupLocation,
                String dropoffLocation, ITimeSlot timeSlot) {
        this.rideId = rideId;
        this.driver = driver;
        this.pickupLocation = pickupLocation;
        this.dropoffLocation = dropoffLocation;
        this.timeSlot = timeSlot;
    }//big o is 1

    @Override
    public int getRideId() {
        return rideId;
    }//big o is 1

    @Override
    public IDriver getDriver() {
        return driver;
    }//big o is 1

    @Override
    public String getPickupLocation() {
        return pickupLocation;
    }//big o is 1

    @Override
    public String getDropoffLocation() {
        return dropoffLocation;
    }//big o is 1

    @Override
    public ITimeSlot getTimeSlot() {
        return timeSlot;
    }//big o is 1

    @Override
    public abstract boolean hasRider(int riderId);

    @Override
    public int compareTo(IRide other) {
        return Integer.compare(this.rideId, other.getRideId());
    }//big o is 1

    @Override
    public String toString() {
        return "Ride ID: " + rideId +
                ", Pickup Location: " + pickupLocation +
                ", Dropoff Location: " + dropoffLocation +
                ", Pickup Time: " + timeSlot.getStart() +
                ", Dropoff Time: " + timeSlot.getEnd() +
                ", Driver: " + driver;
    }
}
