package ro.unitbv.chargegrid.common;

import java.time.Instant;

/** Corpul JSON al oricărui răspuns de eroare. */
public record ApiError(Instant timestamp, int status, String error, String message, String path) {
}
