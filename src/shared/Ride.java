package shared;

public abstract class Ride {
    private User passenger;
    private Driver driver;
    private Location pickUpLoc;
    private Location dropOffLoc;
    private double distanceKm;
    private double fareAmount;
    private String status;

    public Ride(User passenger, Location pickUpLoc, Location dropOffLoc) throws InvalidLocationException{
        if(pickUpLoc == null || dropOffLoc == null) {
            throw new InvalidLocationException("Both locations are required");
        }
        this.driver = null;
        this.passenger = passenger;
        this.pickUpLoc = pickUpLoc;
        this.dropOffLoc = dropOffLoc;
        this.status = "Pending";
        this.distanceKm = pickUpLoc.getDistanceTo(dropOffLoc);
        this.fareAmount = calculateFare();
    }

    //----------------Methods----------------//
    public abstract double calculateFare();
    public abstract int getTripDuration(); // Uses milliseconds
    public abstract int getVehicleStepMs(); // Uses milliseconds

    public void startRide(){
        if("Accepted".equals(status)){
            this.status = "In Progress";
        }
    }

    // Getters and Setters
    public Driver getDriver() { return driver; }
    public User getPassenger() { return passenger; }
    public Location getPickUpLoc() { return pickUpLoc; }
    public Location getDropOffLoc() { return dropOffLoc; }
    public double getDistanceKm() { return distanceKm; }
    public double getFareAmount() { return fareAmount; }
    public String getStatus() { return status; }

    public void setDriver(Driver driver) { this.driver = driver; }
    public void setDistanceKm(double distanceKm) {
        if(distanceKm > 0){
            this.distanceKm = distanceKm;
            calculateFare();
        }
    }
    public void setFareAmount(double fareAmount) { this.fareAmount = fareAmount; }
    public void setStatus(String status) { this.status = status; }
}
