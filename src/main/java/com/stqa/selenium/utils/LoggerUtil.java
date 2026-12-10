package com.stqa.selenium.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Single logger used across page objects and tests; writes to logs/automation.log (see log4j2.xml). */
public final class LoggerUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger("automation");

    private LoggerUtil() {
    }

    public static Logger get() {
        return LOGGER;
    }
}
