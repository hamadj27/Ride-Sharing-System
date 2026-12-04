
public class PrivateRide extends Ride implements IPrivateRide {

    private final IRider rider;

    public PrivateRide(int rideId, IDriver driver, String pickupLocation,
                       String dropoffLocation, ITimeSlot timeSlot, IRider rider) {

        super(rideId, driver, pickupLocation, dropoffLocation, timeSlot);
        this.rider = rider;

    }//big o is 1

    @Override
    public IRider getRider() {
        return rider;
    }//big o is 1

    @Override
    public boolean hasRider(int riderId) {
        return rider != null && rider.getId() == riderId;
    }//big o is 1
}
