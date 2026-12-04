package org.example;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Objects;

    public class MutableClock extends Clock {

        private Instant currentInstant;
        private final ZoneId zone;

        public MutableClock(Instant instant, ZoneId zone) {
            this.currentInstant = Objects.requireNonNull(instant);
            this.zone = Objects.requireNonNull(zone);
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return new MutableClock(currentInstant, zone);
        }

        @Override
        public Instant instant() {
            return currentInstant;
        }

        public void setInstant(Instant instant) {
            this.currentInstant = Objects.requireNonNull(instant);
        }
    }

