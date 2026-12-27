package net.justmili.mcl.v1.common.util;

import org.slf4j.Logger;

public class ModUtil {

    public static void specialInitMessage(Logger logger, String modName, String modId, String modVersion, VersionType versionType) {
        if (versionType.hasWarning()) {
            logger.info("Initializing {} ({}) version {} ({})", modName, modId, modVersion, versionType.getWarning());
        } else {
            logger.info("Initializing {} ({}) version {}", modName, modId, modVersion);
        }
    }

    public enum VersionType {
        INTEGRATED("Integrated stripped build! Temporarily embedded in Vein n' Timber."),
        CUSTOM("Custom build! Do not redistribute.");

        private final String warning;

        VersionType(String warning) {
            this.warning = warning;
        }

        public String getWarning() {
            return warning;
        }

        public boolean hasWarning() {
            return !warning.isEmpty();
        }
    }
}