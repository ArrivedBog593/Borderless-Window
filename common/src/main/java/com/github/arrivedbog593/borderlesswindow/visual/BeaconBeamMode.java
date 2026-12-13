package com.github.arrivedbog593.borderlesswindow.visual;

/**
 * How beacon beams are drawn (see SkyState and BeaconRendererMixin).
 * <p>
 * - NORMAL: vanilla (default). The top section of the beam is drawn 1024
 *   blocks tall, so it rises far past the build limit.
 * - BUILD_LIMIT: cut off at the build limit, the highest block that can be
 *   placed: the beam no longer crosses the sky above the world.
 * - HIDDEN: no beam at all.
 * <p>
 * Drawing only: the beacon, its pyramid and its effects work as always.
 */
public enum BeaconBeamMode {
    NORMAL("borderlesswindow.beacon_beam_mode.normal"),
    BUILD_LIMIT("borderlesswindow.beacon_beam_mode.build_limit"),
    HIDDEN("borderlesswindow.beacon_beam_mode.hidden");

    private final String translationKey;

    BeaconBeamMode(String translationKey) {
        this.translationKey = translationKey;
    }

    public String getTranslationKey() {
        return translationKey;
    }
}
