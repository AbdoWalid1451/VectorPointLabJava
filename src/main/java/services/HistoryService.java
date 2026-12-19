package services;

import java.util.ArrayList;
import java.util.List;

import models.HistoryEntry;

/** In-memory calculation history shared by both labs. */
public class HistoryService {
    private final List<HistoryEntry> entries = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();

    public List<HistoryEntry> entries() {
        return new ArrayList<>(entries);
    }

    public void add(HistoryEntry entry) {
        entries.add(entry);
        notifyListeners();
    }

    public void clear() {
        entries.clear();
        notifyListeners();
    }

    public void subscribe(Runnable listener) {
        listeners.add(listener);
    }

    public int size() {
        return entries.size();
    }

    private void notifyListeners() {
        for (Runnable listener : new ArrayList<>(listeners)) {
            listener.run();
        }
    }
}
