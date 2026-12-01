package com.example.localizacin

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class Ejercicio1Activity : AppCompatActivity(), LocationListener {

    private lateinit var tvSalida1: TextView
    private lateinit var locationManager: LocationManager
    private var distanciaTotalMetros = 0.0
    private var ultimaUbicacion: Location? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ejercicio1)

        tvSalida1 = findViewById(R.id.tvSalida1)
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        iniciarSeguimiento()
    }

    private fun iniciarSeguimiento() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            log("Permisos de ubicación no concedidos.")
            return
        }

        val proveedor = when {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> {
                log("No hay proveedores habilitados.")
                return
            }
        }

        log("Usando proveedor: $proveedor")
        val last = locationManager.getLastKnownLocation(proveedor)
        if (last != null) {
            ultimaUbicacion = last
            procesarUbicacion(last)
        }

        locationManager.requestLocationUpdates(proveedor, 5000L, 0f, this)
    }

    override fun onLocationChanged(location: Location) {
        if (ultimaUbicacion != null) {
            val dist = calcularDistanciaHaversine(
                ultimaUbicacion!!.latitude,
                ultimaUbicacion!!.longitude,
                location.latitude,
                location.longitude
            )
            // Si el salto es razonable (> 0.5m para evitar ruido estático)
            if (dist > 0.5) {
                distanciaTotalMetros += dist
            }
        }
        ultimaUbicacion = location
        procesarUbicacion(location)
    }

    private fun procesarUbicacion(loc: Location) {
        val lat = loc.latitude
        val lon = loc.longitude
        val speed = if (loc.hasSpeed()) loc.speed else 0.0f
        log("Lat: $lat\nLon: $lon\nVelocidad: $speed m/s\nDistancia Total: ${String.format("%.2f", distanciaTotalMetros)} m\n-------------------\n")
    }

    private fun calcularDistanciaHaversine(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val radioTierraKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return radioTierraKm * c * 1000.0
    }

    private fun log(texto: String) {
        tvSalida1.append("$texto\n")
    }

    override fun onPause() {
        super.onPause()
        if (::locationManager.isInitialized) {
            locationManager.removeUpdates(this)
        }
    }
}
