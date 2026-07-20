package com.hospital.procesador.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.Map;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String topicSenales = "senales_vitales";
    private String topicAlertas = "alertas";
    private Map<String, Rango> umbrales = new LinkedHashMap<>();

    public String getTopicSenales() {
        return topicSenales;
    }

    public void setTopicSenales(String topicSenales) {
        this.topicSenales = topicSenales;
    }

    public String getTopicAlertas() {
        return topicAlertas;
    }

    public void setTopicAlertas(String topicAlertas) {
        this.topicAlertas = topicAlertas;
    }

    public Map<String, Rango> getUmbrales() {
        return umbrales;
    }

    public void setUmbrales(Map<String, Rango> umbrales) {
        this.umbrales = umbrales;
    }

    public static class Rango {
        private double min;
        private double max;
        private String unidad;
        private String anomaliaAlta;
        private String anomaliaBaja;

        public double getMin() {
            return min;
        }

        public void setMin(double min) {
            this.min = min;
        }

        public double getMax() {
            return max;
        }

        public void setMax(double max) {
            this.max = max;
        }

        public String getUnidad() {
            return unidad;
        }

        public void setUnidad(String unidad) {
            this.unidad = unidad;
        }

        public String getAnomaliaAlta() {
            return anomaliaAlta;
        }

        public void setAnomaliaAlta(String anomaliaAlta) {
            this.anomaliaAlta = anomaliaAlta;
        }

        public String getAnomaliaBaja() {
            return anomaliaBaja;
        }

        public void setAnomaliaBaja(String anomaliaBaja) {
            this.anomaliaBaja = anomaliaBaja;
        }
    }
}
