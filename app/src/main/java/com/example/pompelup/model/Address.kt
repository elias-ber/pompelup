package com.example.pompelup.model

data class AddressResponse(
    val features: List<Address>
)

data class Address(
    val properties: AddressProperties,
    val geometry: AddressGeometry
)

data class AddressProperties(
    val label: String
)

// Format GeoJSON : [longitude, latitude]
data class AddressGeometry(
    val coordinates: List<Double>
)