
public class SharedRide extends Ride implements ISharedRide {

    private final IBST<Integer, IRider> participants;

    public SharedRide(IBST<Integer, IRider> participants,
                      int rideId, IDriver driver,
                      String pickupLocation,
                      String dropoffLocation,
                      ITimeSlot timeSlot) {

        super(rideId, driver, pickupLocation, dropoffLocation, timeSlot);
        this.participants = participants;

    }//big o is 1

    @Override
    public LinkedList<IRider> getParticipants() {
        return participants.inOrder();
    }//big o is n

    @Override
    public boolean addParticipant(IRider rider) {
        if (rider == null) {
            return false;
        }

        return participants.insert(rider.getId(), rider);
    }//big o is h

    @Override
    public boolean removeParticipantById(int riderId) {
        return participants.removeKey(riderId);
    }//big o is h

    @Override
    public boolean isEmpty() {
        return participants.empty();
    }//big o is 1

    @Override
    public boolean hasRider(int riderId) {
        return participants.findKey(riderId);
    }//big o is h
}
