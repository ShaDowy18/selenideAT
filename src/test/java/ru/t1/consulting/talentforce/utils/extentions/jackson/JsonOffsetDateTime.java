package ru.t1.consulting.talentforce.utils.extentions.jackson;

import ru.t1.consulting.talentforce.utils.extentions.jackson.chrono.ChronoDeserializer;
import ru.t1.consulting.talentforce.utils.extentions.jackson.chrono.ChronoSerializer;

import java.time.format.DateTimeFormatter;

public class JsonOffsetDateTime {

    /**
     * <p> yyyy-MM-dd'T'HH:mm:ss.SSS </p>
     * <p> like 2011-12-03T10:15:30.001+01:00 </p>
     */
    public static class IsoDateTimeZoneS extends ChronoSerializer {
        public IsoDateTimeZoneS() {
            super(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        }
    }

    /**
     * <p> yyyy-MM-dd'T'HH:mm:ss.SSSZ </p>
     * <p> like 2011-12-03T10:15:30.001+01:00 </p>
     */
    public static class IsoDateTimeZoneD extends ChronoDeserializer.FromDateTimeAndZone {
        public IsoDateTimeZoneD() {
            super(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        }
    }

    /**
     * <p> yyyy-MM-dd HH:mm:ss </p>
     * <p> like 2011-12-03T10:15:30 </p>
     */
    public static class IsoDateTimeS extends ChronoSerializer {
        public IsoDateTimeS() {
            super(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
    }

    /**
     * <p> yyyy-MM-dd HH:mm:ss </p>
     * <p> like 2011-12-03 10:15:30 </p>
     */
    public static class IsoDateTimeD extends ChronoDeserializer.FromDateTime {
        public IsoDateTimeD() {
            super(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
    }

    /**
     * <p> yyyy-MM-dd</p>
     * <p> like 2011-12-03 </p>
     */
    public static class IsoDateS extends ChronoSerializer {
        public IsoDateS() {
            super(DateTimeFormatter.ISO_LOCAL_DATE);
        }
    }

    /**
     * <p> yyyy-MM-dd</p>
     * <p> like 2011-12-03 </p>
     */
    public static class IsoDateD extends ChronoDeserializer.FromDate {
        public IsoDateD() {
            super(DateTimeFormatter.ISO_LOCAL_DATE);
        }
    }
}
