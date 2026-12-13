package com.example.pompelup.viewmodel

import com.example.pompelup.model.Geom
import com.example.pompelup.model.Station
import com.example.pompelup.model.User

// Données fictives partagées par les tests

fun fakeStation(
    id: Long,
    gazole: Double? = null,
    e10: Double? = null
) = Station(
    id = id,
    adresse = "Adresse $id",
    ville = "Paris",
    cp = "75001",
    geom = Geom(lon = 2.35, lat = 48.85),
    gazole = gazole,
    sp95 = null,
    sp98 = null,
    e10 = e10,
    e85 = null,
    gplc = null,
    gazoleMaj = null,
    sp95Maj = null,
    sp98Maj = null,
    e10Maj = null,
    e85Maj = null,
    gplcMaj = null,
    ruptureTemporaire = null,
    ruptureDefinitive = null,
    services = null,
    automate24h = null,
    horaires = null
)

val fakeUser = User(
    id = "user-1",
    username = "Alex",
    mail = "alex@test.fr",
    createdAt = "2026-12-01T10:00:00.000Z",
    updatedAt = "2026-12-01T10:00:00.000Z"
)
