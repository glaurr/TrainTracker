/**
 * -------------------------------------------------------------
 * ██████╗ ██╗      █████╗ ██╗   ██╗██████╗ ██████╗
 * ██╔════╝ ██║     ██╔══██╗██║   ██║██╔══██╗██╔══██╗
 * ██║  ███╗██║     ███████║██║   ██║██████╔╝██████╔╝
 * ██║   ██║██║     ██╔══██║██║   ██║██╔══██╗██╔══██╗
 * ╚██████╔╝███████╗██║  ██║╚██████╔╝██║  ██║██║  ██║
 * ╚═════╝ ╚══════╝╚═╝  ╚═╝ ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═╝
 * -------------------------------------------------------------
 * Copyright 2026 Popescu "GLauRR" Laurentiu-Georgian
 * Github page of the project: https://github.com/glaurr/TrainTracker
 * -------------------------------------------------------------
 */
package com.example.traintracker;

public class Trip {
    int id;
    String route;
    String details;
    String km;
    String durationText;

    /**
     * Constructs a new Trip object.
     *
     * @param id The unique identifier for the trip.
     * @param start The starting station of the trip.
     * @param end The destination station of the trip.
     * @param type The type of the train (e.g., "IR", "R").
     * @param number The number of the train.
     * @param kmValue The distance of the trip in kilometers.
     * @param durationValue The duration of the trip in minutes.
     * @param date The date of the trip.
     * @param startTime The departure time of the trip.
     * @param endTime The arrival time of the trip.
     */
    public Trip(int id, String start, String end, String type, String number, int kmValue, int durationValue, String date, String startTime, String endTime) {
        this.id = id;
        this.route = start + " -> " + end;

        this.details = type + " " + number + " • " + date + "\n" + startTime + " - " + endTime;

        this.km = kmValue + " km";

        if (durationValue > 0) {
            this.durationText = durationValue + " min";
        } else {
            this.durationText = "--";
        }
    }
}