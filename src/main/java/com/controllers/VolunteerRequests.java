package com.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import com.location.Coordinates;
import com.location.MapTools;
import com.model.AidRequest;
import com.model.RecommendedRequest;
import com.model.ReliefApplication;
import com.model.Volunteer;
import javafx.application.Platform;

/**
 * Loads the open requests a volunteer can take, with drive times.
 * Drive times come from the map service, so they are looked up in the
 * background and remembered, and the screen is updated when they are ready.
 */
public final class VolunteerRequests {

    /** Drive times already looked up, by request id. */
    private static final HashMap<UUID, Double> DRIVE_MINUTES = new HashMap<>();
    /** Whose drive times are remembered (they depend on where the volunteer is). */
    private static UUID timesFor;

    private VolunteerRequests() {
    }

    /**
     * Loads the open requests in the background, then hands them to the screen.
     * Requests matching the volunteer's skills come first, then the closest ones.
     * If the map service can't be reached, the requests are still shown without drive times.
     *
     * @param done what to do with the requests once they are loaded (runs on the UI thread)
     */
    public static void load(Consumer<List<RecommendedRequest>> done) {
        ReliefApplication app = ReliefApplication.getInstance();
        Volunteer volunteer = app.getCurrentVolunteer();
        ArrayList<AidRequest> open = app.getOpenRequestsForVolunteer();
        if (volunteer == null) {
            done.accept(new ArrayList<RecommendedRequest>());
            return;
        }

        synchronized (DRIVE_MINUTES) {
            if (!volunteer.getUserId().equals(timesFor)) {
                DRIVE_MINUTES.clear();
                timesFor = volunteer.getUserId();
            }
        }

        Thread worker = new Thread(() -> {
            // Drive time from the volunteer (their address or first service ZIP code)
            // to each request. Times already looked up are reused.
            HashMap<UUID, Double> minutes = new HashMap<>();
            Coordinates start = MapPlaces.of(volunteer);
            for (AidRequest request : open) {
                Double known;
                synchronized (DRIVE_MINUTES) {
                    known = DRIVE_MINUTES.get(request.getRequestId());
                }
                if (known != null) {
                    minutes.put(request.getRequestId(), known);
                    continue;
                }
                try {
                    Coordinates end = MapPlaces.of(request.getStreetAddress());
                    if (start != null && end != null) {
                        minutes.put(request.getRequestId(),
                                MapTools.getInstance().getDrivingTime(start, end) / 60.0);
                    }
                } catch (Exception exception) {
                    // The map service is unavailable; show this request without a drive time.
                }
            }

            ArrayList<RecommendedRequest> result = new ArrayList<>();
            for (AidRequest request : open) {
                double drive = minutes.getOrDefault(request.getRequestId(), Double.MAX_VALUE);
                boolean matches = volunteer.hasSkill(request.getCategory());
                result.add(new RecommendedRequest(request, matches, drive,
                        matches ? "Matches your skill" : "Open request"));
            }
            result.sort((a, b) -> {
                if (a.isRecommended() != b.isRecommended()) {
                    return a.isRecommended() ? -1 : 1;
                }
                return Double.compare(a.getDrivingMinutes(), b.getDrivingMinutes());
            });

            synchronized (DRIVE_MINUTES) {
                DRIVE_MINUTES.putAll(minutes);
            }
            Platform.runLater(() -> {
                done.accept(result);
            });
        });
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * Gets a drive time that was already looked up.
     *
     * @param request the request
     * @return the minutes, or Double.MAX_VALUE if it is not known
     */
    public static double driveMinutes(AidRequest request) {
        if (request == null || request.getRequestId() == null) {
            return Double.MAX_VALUE;
        }
        synchronized (DRIVE_MINUTES) {
            return DRIVE_MINUTES.getOrDefault(request.getRequestId(), Double.MAX_VALUE);
        }
    }
}
