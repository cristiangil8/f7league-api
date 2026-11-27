package com.f7league.f7league_api.model;

import java.time.LocalDate;

public class CloseRegistrationRequest {

    private LocalDate date;

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}
