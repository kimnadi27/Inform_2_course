package pr13;

import java.util.ArrayList;
import java.util.List;

/** Хранилище бронирований в памяти. */
public class BookingRepository {
    private final List<Booking> bookings = new ArrayList<>();

    public void save(Booking booking) { bookings.add(booking); }

    /** Новый список бронирований комнаты; изменение результата не влияет на хранилище. */
    public List<Booking> findByRoom(String roomId) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.roomId().equals(roomId)) result.add(b);
        }
        return result;
    }

    public int size() { return bookings.size(); }
}
