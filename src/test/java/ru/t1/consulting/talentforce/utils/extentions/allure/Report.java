package ru.t1.consulting.talentforce.utils.extentions.allure;

import io.qameta.allure.Allure;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;

public class Report {
    /**
     * перегрузка {@link PrintStream}, при вызове printLn прикрепляет строку в файл с именем logName
     */
    public static class AllurePrintStream extends PrintStream {
        private final String logName;

        public AllurePrintStream(String logName) throws UnsupportedEncodingException {
            super(new ByteArrayOutputStream(), false, "UTF-8");
            this.logName = logName;
        }

        @Override
        public void println(String x) {
            Allure.attachment(logName, x);
        }
    }
}
