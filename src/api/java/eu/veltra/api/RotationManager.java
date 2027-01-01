package eu.veltra.api;

/** Shared Veltra rotations. Call on the client thread while in a world. */
public interface RotationManager {
    record Angles(float yaw, float pitch) {}

    Angles player();
    Angles camera();
    boolean isRotating();
    boolean isOwner();
    int priority();

    /** Degrees per update. A higher priority blocks lower priority requests. */
    default boolean update(float yaw, float pitch, float speed, float returnSpeed,
                           int timeout, int priority) {
        return update(yaw, pitch, speed, speed, returnSpeed, returnSpeed, timeout, priority, false);
    }

    boolean update(float yaw, float pitch, float yawSpeed, float pitchSpeed,
                   float yawReturnSpeed, float pitchReturnSpeed, int timeout,
                   int priority, boolean clientRotation);

    /** Release only this addon's current request. */
    boolean cancel();
}
