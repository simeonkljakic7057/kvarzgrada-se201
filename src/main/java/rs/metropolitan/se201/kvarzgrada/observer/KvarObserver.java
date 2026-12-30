package rs.metropolitan.se201.kvarzgrada.observer;

import rs.metropolitan.se201.kvarzgrada.model.Kvar;
import rs.metropolitan.se201.kvarzgrada.model.StatusKvara;

/**
 * Observer interfejs za praćenje promena statusa kvara (P4-EO5, FZ-11).
 */
public interface KvarObserver {
    void onStatusPromenjen(Kvar kvar, StatusKvara stariStatus, StatusKvara noviStatus);
}
