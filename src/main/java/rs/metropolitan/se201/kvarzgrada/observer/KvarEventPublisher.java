package rs.metropolitan.se201.kvarzgrada.observer;

import rs.metropolitan.se201.kvarzgrada.model.Kvar;
import rs.metropolitan.se201.kvarzgrada.model.StatusKvara;

import java.util.ArrayList;
import java.util.List;

/**
 * Publisher za Observer šablon dizajna (P4-EO5).
 */
public class KvarEventPublisher {
    private final List<KvarObserver> observers = new ArrayList<>();

    public void pretplati(KvarObserver observer) {
        observers.add(observer);
    }

    public void obavestiPromenuStatusa(Kvar kvar, StatusKvara stariStatus, StatusKvara noviStatus) {
        for (KvarObserver observer : observers) {
            observer.onStatusPromenjen(kvar, stariStatus, noviStatus);
        }
    }
}
