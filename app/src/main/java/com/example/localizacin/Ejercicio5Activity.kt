package com.example.localizacin

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class Ejercicio5Activity : AppCompatActivity(), LocationListener {

    private lateinit var btnAltaPrecision: Button
    private lateinit var btnAhorroBateria: Button
    private lateinit var tvModoActivo: TextView
    private lateinit var tvSalida5: TextView
    private lateinit var locationManager: LocationManager

    private var proveedorActual: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ejercicio5)

        btnAltaPrecision = findViewById(R.id.btnAltaPrecision)
        btnAhorroBateria = findViewById(R.id.btnAhorroBateria)
        tvModoActivo = findViewById(R.id.tvModoActivo)
        tvSalida5 = findViewById(R.id.tvSalida5)
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        btnAltaPrecision.setOnClickListener {
            cambiarProveedor(LocationManager.GPS_PROVIDER, "Alta Precisión (GPS)")
        }

        btnAhorroBateria.setOnClickListener {
            cambiarProveedor(LocationManager.NETWORK_PROVIDER, "Ahorro de Batería (Red / Wi-Fi)")
        }

        // Por defecto iniciar en Alta Precisión si está disponible
        cambiarProveedor(LocationManager.GPS_PROVIDER, "Alta Precisión (GPS)")
    }

    private fun cambiarProveedor(proveedor: String, nombreModo: String) {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(this, "Permisos de ubicación no concedidos", Toast.LENGTH_SHORT).show()
            return
        }

        if (!locationManager.isProviderEnabled(proveedor)) {
            Toast.makeText(this, "El proveedor $nombreModo no está habilitado en el dispositivo", Toast.LENGTH_LONG).show()
            log("Proveedor $nombreModo deshabilitado.")
            return
        }

        // Remover actualizaciones previas
        locationManager.removeUpdates(this)

        proveedorActual = proveedor
        tvModoActivo.text = "Modo activo: $nombreModo"
        log("Cambiado a modo: $nombreModo")

        val last = locationManager.getLastKnownLocation(proveedor)
        if (last != null) {
            mostrarLectura(last, nombreModo)
        }

        locationManager.requestLocationUpdates(proveedor, 4000L, 1f, this)
    }

    override fun onLocationChanged(location: Location) {
        val modo = if (location.provider == LocationManager.GPS_PROVIDER) "Alta Precisión (GPS)" else "Ahorro de Batería (Red)"
        mostrarLectura(location, modo)
    }

    private fun mostrarLectura(loc: Location, modo: String) {
        val lat = loc.latitude
        val lon = loc.longitude
        val accuracy = if (loc.hasAccuracy()) "${loc.accuracy} metros" else "Desconocida"
        log("[$modo]\n Lat: $lat\n Lon: $lon\n Precisión: $accuracy\n-------------------\n")
    }

    private fun log(texto: String) {
        tvSalida5.append("$texto\n")
    }

    override fun onPause() {
        super.onPause()
        if (::locationManager.isInitialized) {
            locationManager.removeUpdates(this)
        }
    }
}
