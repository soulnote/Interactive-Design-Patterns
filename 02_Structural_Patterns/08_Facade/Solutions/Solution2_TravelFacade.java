/**
 * Solution 2: Travel Booking Facade
 */

class FlightBooking { void book() { } }
class HotelBooking { void reserve() { } }
class CarRental { void rent() { } }

class TravelFacade {
    private FlightBooking flight;
    private HotelBooking hotel;
    private CarRental car;
    
    public TravelFacade() {
        this.flight = new FlightBooking();
        this.hotel = new HotelBooking();
        this.car = new CarRental();
    }
    
    public void bookTrip() {
        flight.book();
        hotel.reserve();
        car.rent();
    }
}

public class Solution2_TravelFacade {
    public static void main(String[] args) {
        TravelFacade travel = new TravelFacade();
        travel.bookTrip();
    }
}
