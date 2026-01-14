package com.example.sunfieldapp.data.api.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class OsrmResponse {
    @SerializedName("routes")
    public List<Route> routes;

    public static class Route {
        @SerializedName("distance")
        public double distance;
        @SerializedName("duration")
        public double duration;
        @SerializedName("geometry")
        public Geometry geometry;
    }

    public static class Geometry {
        @SerializedName("coordinates")
        public List<List<Double>> coordinates;
    }
}
