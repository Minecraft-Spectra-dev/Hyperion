package dev.hyperion.api;

import java.util.List;

/** Fabric client entrypoint "hyperion:settings". The settings are listed on the panel page for mods. */
@FunctionalInterface
public interface HyperionSettings {
    List<HyperionSetting<?>> settings();
}
