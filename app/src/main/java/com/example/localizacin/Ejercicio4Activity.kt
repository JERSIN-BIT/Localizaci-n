package com.example.localizacin

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import java.util.Locale

class Ejercicio4Activity : AppCompatActivity(), LocationListener {

    private lateinit var tvSalida4: TextView
    private lateinit var locationManager: LocationManager
    private lateinit var geocoder: Geocoder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ejercicio4)

        tvSalida4 = findViewById(R.id.tvSalida4)
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        geocoder = Geocoder(this, Locale.getDefault())

        iniciarGeocodificacion()
    }

    private fun iniciarGeocodificacion() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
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

        val last = locationManager.getLastKnownLocation(proveedor)
        if (last != null) {
            procesarUbicacionYDireccion(last)
        }

        locationManager.requestLocationUpdates(proveedor, 10000L, 5f, this)
        log("Escuchando actualizaciones para Geocoder...")
    }

    override fun onLocationChanged(location: Location) {
        procesarUbicacionYDireccion(location)
    }

    private fun procesarUbicacionYDireccion(location: Location) {
        val lat = location.latitude
        val lon = location.longitude

        log("Coordenadas: Lat $lat, Lon $lon")

        if (!Geocoder.isPresent()) {
            log("Geocoder no está disponible en este dispositivo.")
            return
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(lat, lon, 1) { addresses ->
                    runOnUiThread {
                        mostrarDireccion(addresses)
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(lat, lon, 1)
                mostrarDireccion(addresses)
            }
        } catch (e: Exception) {
            log("Error al obtener dirección: ${e.message}")
        }
    }

    private fun mostrarDireccion(addresses: List<Address>?) {
        if (!addresses.isNullOrEmpty()) {
            val address = addresses[0]
            val calle = address.getAddressLine(0) ?: "Calle desconocida"
            val ciudad = address.locality ?: address.subAdminArea ?: "Ciudad desconocida"
            val pais = address.countryName ?: "País desconocido"

            log("-> Dirección:\n   Calle: $calle\n   Ciudad: $ciudad\n   País: $pais\n-------------------\n")
        } else {
            log("-> No se encontró dirección para estas coordenadas.\n-------------------\n")
        }
    }

    private fun log(texto: String) {
        tvSalida4.append("$texto\n")
    }

    override fun onPause() {
        super.onPause()
        if (::locationManager.isInitialized) {
            locationManager.removeUpdates(this)
        }
    }
}
