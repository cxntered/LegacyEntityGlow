package dev.cxntered.legacyentityglow.config;

import org.polyfrost.oneconfig.api.toggle.v1.ModToggle;

public class OneConfigToggle implements ModToggle {
    @Override
    public boolean isEnabled() {
        return ModConfig.enabled.get();
    }

    @Override
    public void setEnabled(boolean enabled) {
        ModConfig.enabled.set(enabled);
    }
}
